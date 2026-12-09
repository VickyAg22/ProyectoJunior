package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.dto.TareaRequest;
import com.proyecto.proyectojunior.dto.TareaResponse;
import com.proyecto.proyectojunior.exception.ConflictoException;
import com.proyecto.proyectojunior.exception.RecursoNoEncontradoException;
import com.proyecto.proyectojunior.model.Proyecto;
import com.proyecto.proyectojunior.model.Tarea;
import com.proyecto.proyectojunior.model.Usuario;
import com.proyecto.proyectojunior.repository.ProyectoRepository;
import com.proyecto.proyectojunior.repository.TareaRepository;
import com.proyecto.proyectojunior.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TareaService {

    private static final String NOMBRE_DUPLICADO = "Ya existe una tarea con ese nombre en este proyecto";
    private static final String TAREA_NO_ENCONTRADA = "Tarea no encontrada";

    private final TareaRepository tareaRepository;
    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final AccesoProyectoService accesoProyectoService;
    private final ArchivoService archivoService;

    public TareaService(TareaRepository tareaRepository,
                        ProyectoRepository proyectoRepository,
                        UsuarioRepository usuarioRepository,
                        UsuarioService usuarioService,
                        AccesoProyectoService accesoProyectoService,
                        ArchivoService archivoService) {
        this.tareaRepository = tareaRepository;
        this.proyectoRepository = proyectoRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.accesoProyectoService = accesoProyectoService;
        this.archivoService = archivoService;
    }

    @Transactional
    public TareaResponse crear(String nombreAutenticado, Long idProyecto, TareaRequest request) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, usuario);
        String nombre = request.nombreTarea().trim();

        if (tareaRepository.existsByProyectoIdAndNombreTarea(proyecto.getId(), nombre)) {
            throw new ConflictoException(NOMBRE_DUPLICADO);
        }

        Tarea tarea = new Tarea();
        tarea.setNombreTarea(nombre);
        tarea.setDescripcion(request.descripcion().trim());
        tarea.setProyecto(proyecto);
        return TareaResponse.desde(tareaRepository.save(tarea));
    }

    @Transactional(readOnly = true)
    public List<TareaResponse> listar(String nombreAutenticado, Long idProyecto) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerVisible(idProyecto, usuario).proyecto();
        return tareaRepository.findByProyectoIdOrderByIdAsc(proyecto.getId())
                .stream()
                .map(TareaResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public TareaResponse obtener(String nombreAutenticado, Long idProyecto, Long idTarea) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerVisible(idProyecto, usuario).proyecto();
        return TareaResponse.desde(buscarTarea(idTarea, proyecto));
    }

    @Transactional
    public TareaResponse actualizar(String nombreAutenticado, Long idProyecto, Long idTarea,
                                    TareaRequest request) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, usuario);
        Tarea tarea = buscarTarea(idTarea, proyecto);
        String nuevoNombre = request.nombreTarea().trim();

        boolean cambioNombre = !nuevoNombre.equals(tarea.getNombreTarea());
        if (cambioNombre && tareaRepository.existsByProyectoIdAndNombreTarea(proyecto.getId(), nuevoNombre)) {
            throw new ConflictoException(NOMBRE_DUPLICADO);
        }

        tarea.setNombreTarea(nuevoNombre);
        tarea.setDescripcion(request.descripcion().trim());
        return TareaResponse.desde(tarea);
    }

    @Transactional
    public void eliminar(String nombreAutenticado, Long idProyecto, Long idTarea) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, usuario);
        Tarea tarea = buscarTarea(idTarea, proyecto);
        archivoService.programarBorradoDeTarea(tarea.getId());
        tareaRepository.delete(tarea);
    }

    // PER-10: solo el administrador asigna, y solo a un colaborador del proyecto
    @Transactional
    public TareaResponse asignar(String nombreAutenticado, Long idProyecto, Long idTarea,
                                 String nombreResponsable) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, usuario);
        Tarea tarea = buscarTarea(idTarea, proyecto);

        Usuario responsable = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreResponsable.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("El nombre de usuario no existe"));

        if (!proyectoRepository.existsByIdAndColaboradoresId(proyecto.getId(), responsable.getId())) {
            throw new ConflictoException("La tarea solo puede asignarse a un colaborador del proyecto");
        }

        tarea.setResponsable(responsable);
        return TareaResponse.desde(tarea);
    }

    @Transactional
    public TareaResponse quitarAsignacion(String nombreAutenticado, Long idProyecto, Long idTarea) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, usuario);
        Tarea tarea = buscarTarea(idTarea, proyecto);

        if (tarea.getResponsable() == null) {
            throw new ConflictoException("La tarea no tiene un responsable asignado");
        }

        tarea.setResponsable(null);
        return TareaResponse.desde(tarea);
    }

    // PER-18: la tarea se busca dentro del proyecto indicado, no solo por su id
    private Tarea buscarTarea(Long idTarea, Proyecto proyecto) {
        return tareaRepository.findByIdAndProyectoId(idTarea, proyecto.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(TAREA_NO_ENCONTRADA));
    }
}