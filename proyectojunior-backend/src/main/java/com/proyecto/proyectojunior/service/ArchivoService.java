package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.dto.ArchivoResponse;
import com.proyecto.proyectojunior.exception.AccesoDenegadoException;
import com.proyecto.proyectojunior.exception.RecursoNoEncontradoException;
import com.proyecto.proyectojunior.exception.SolicitudInvalidaException;
import com.proyecto.proyectojunior.model.Archivo;
import com.proyecto.proyectojunior.model.Proyecto;
import com.proyecto.proyectojunior.model.RolEnProyecto;
import com.proyecto.proyectojunior.model.Tarea;
import com.proyecto.proyectojunior.model.Usuario;
import com.proyecto.proyectojunior.repository.ArchivoRepository;
import com.proyecto.proyectojunior.repository.TareaRepository;
import com.proyecto.proyectojunior.service.AccesoProyectoService.ProyectoConRol;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

// Servicio para manejar las operaciones relacionadas con archivos, incluyendo subir, listar, descargar y eliminar archivos asociados a tareas y proyectos.
@Service
public class ArchivoService {

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(
            "pdf", "png", "jpg", "jpeg", "gif", "txt",
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "zip");
    private static final String TAREA_NO_ENCONTRADA = "Tarea no encontrada";
    private static final String ARCHIVO_NO_ENCONTRADO = "Archivo no encontrado";

    public record Descarga(Resource recurso, String nombreOriginal) {}

    private final ArchivoRepository archivoRepository;
    private final TareaRepository tareaRepository;
    private final UsuarioService usuarioService;
    private final AccesoProyectoService accesoProyectoService;
    private final AlmacenamientoService almacenamientoService;

    public ArchivoService(ArchivoRepository archivoRepository,
                          TareaRepository tareaRepository,
                          UsuarioService usuarioService,
                          AccesoProyectoService accesoProyectoService,
                          AlmacenamientoService almacenamientoService) {
        this.archivoRepository = archivoRepository;
        this.tareaRepository = tareaRepository;
        this.usuarioService = usuarioService;
        this.accesoProyectoService = accesoProyectoService;
        this.almacenamientoService = almacenamientoService;
    }

    // PER-11: suben el administrador y el responsable de la tarea
    @Transactional
    public ArchivoResponse subir(String nombreAutenticado, Long idProyecto, Long idTarea,
                                 MultipartFile archivo) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        ProyectoConRol acceso = accesoProyectoService.obtenerComoMiembro(idProyecto, usuario);
        Tarea tarea = buscarTarea(idTarea, acceso.proyecto());

        if (acceso.rol() != RolEnProyecto.ADMINISTRADOR && !esResponsable(tarea, usuario)) {
            throw new AccesoDenegadoException(
                    "Solo el administrador o el responsable de la tarea pueden subir archivos");
        }
        if (archivo == null || archivo.isEmpty()) {
            throw new SolicitudInvalidaException("Debés seleccionar un archivo");
        }

        String nombreOriginal = limpiarNombre(archivo.getOriginalFilename());
        String extension = extensionDe(nombreOriginal);
        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new SolicitudInvalidaException("Tipo de archivo no permitido. Se aceptan: "
                    + String.join(", ", new TreeSet<>(EXTENSIONES_PERMITIDAS)));
        }

        String nombreAlmacenado = almacenamientoService.guardar(archivo, extension);
        try {
            Archivo entidad = new Archivo();
            entidad.setNombreOriginal(nombreOriginal);
            entidad.setRuta(nombreAlmacenado);
            entidad.setTipo(tipoDe(archivo));
            entidad.setSubidoPor(usuario);
            entidad.setTarea(tarea);
            return ArchivoResponse.desde(archivoRepository.save(entidad));
        } catch (RuntimeException e) {
            almacenamientoService.eliminar(nombreAlmacenado);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<ArchivoResponse> listar(String nombreAutenticado, Long idProyecto, Long idTarea) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerVisible(idProyecto, usuario).proyecto();
        Tarea tarea = buscarTarea(idTarea, proyecto);

        return archivoRepository.findByTareaIdOrderByFechaSubidaAsc(tarea.getId())
                .stream()
                .map(ArchivoResponse::desde)
                .toList();
    }

    // PER-15: en proyectos privados descargan los miembros; en públicos, cualquier usuario autenticado
    @Transactional(readOnly = true)
    public Descarga descargar(String nombreAutenticado, Long idProyecto, Long idTarea, Long idArchivo) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerVisible(idProyecto, usuario).proyecto();
        Archivo archivo = buscarArchivo(idArchivo, idTarea, proyecto);
        return new Descarga(almacenamientoService.cargar(archivo.getRuta()), archivo.getNombreOriginal());
    }

    // PER-20: elimina el administrador, o quien lo subió mientras siga asignado a la tarea
    @Transactional
    public void eliminar(String nombreAutenticado, Long idProyecto, Long idTarea, Long idArchivo) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        ProyectoConRol acceso = accesoProyectoService.obtenerComoMiembro(idProyecto, usuario);
        Archivo archivo = buscarArchivo(idArchivo, idTarea, acceso.proyecto());

        boolean esAdministrador = acceso.rol() == RolEnProyecto.ADMINISTRADOR;
        boolean esSubidorYResponsable = archivo.getSubidoPor().getId().equals(usuario.getId())
                && esResponsable(archivo.getTarea(), usuario);
        if (!esAdministrador && !esSubidorYResponsable) {
            throw new AccesoDenegadoException(
                    "Solo el administrador, o quien subió el archivo mientras siga asignado a la tarea, pueden eliminarlo");
        }

        archivoRepository.delete(archivo);
        almacenamientoService.eliminarTrasCommit(List.of(archivo.getRuta()));
    }

    // Se usan al eliminar una tarea o un proyecto: los archivos físicos se borran tras el commit
    public void programarBorradoDeTarea(Long idTarea) {
        almacenamientoService.eliminarTrasCommit(
                rutasDe(archivoRepository.findByTareaIdOrderByFechaSubidaAsc(idTarea)));
    }

    public void programarBorradoDeProyecto(Long idProyecto) {
        List<String> rutas = new ArrayList<>(rutasDe(archivoRepository.findByTareaProyectoId(idProyecto)));
        rutas.addAll(rutasDe(archivoRepository.findByProyectoIdOrderByFechaSubidaAsc(idProyecto)));
        almacenamientoService.eliminarTrasCommit(rutas);
    }

    // PER-18: la tarea y el archivo se buscan dentro del proyecto indicado
    private Tarea buscarTarea(Long idTarea, Proyecto proyecto) {
        return tareaRepository.findByIdAndProyectoId(idTarea, proyecto.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(TAREA_NO_ENCONTRADA));
    }

    private Archivo buscarArchivo(Long idArchivo, Long idTarea, Proyecto proyecto) {
        return archivoRepository
                .findByIdAndTareaIdAndTareaProyectoId(idArchivo, idTarea, proyecto.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(ARCHIVO_NO_ENCONTRADO));
    }

    private boolean esResponsable(Tarea tarea, Usuario usuario) {
        return tarea.getResponsable() != null
                && tarea.getResponsable().getId().equals(usuario.getId());
    }

    private List<String> rutasDe(List<Archivo> archivos) {
        return archivos.stream().map(Archivo::getRuta).toList();
    }

    private String limpiarNombre(String original) {
        String limpio = original == null ? null : StringUtils.getFilename(StringUtils.cleanPath(original));
        if (limpio == null || limpio.isBlank()) {
            throw new SolicitudInvalidaException("El archivo no tiene un nombre válido");
        }
        return limpio.length() > 255 ? limpio.substring(limpio.length() - 255) : limpio;
    }

    private String extensionDe(String nombre) {
        int punto = nombre.lastIndexOf('.');
        return punto < 0 ? "" : nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
    }

    private String tipoDe(MultipartFile archivo) {
        String tipo = archivo.getContentType();
        if (tipo == null || tipo.isBlank()) {
            return "application/octet-stream";
        }
        return tipo.length() > 100 ? tipo.substring(0, 100) : tipo;
    }
}