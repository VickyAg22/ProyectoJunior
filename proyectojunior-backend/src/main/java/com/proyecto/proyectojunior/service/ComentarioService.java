package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.dto.ComentarioRequest;
import com.proyecto.proyectojunior.dto.ComentarioResponse;
import com.proyecto.proyectojunior.exception.AccesoDenegadoException;
import com.proyecto.proyectojunior.exception.RecursoNoEncontradoException;
import com.proyecto.proyectojunior.model.Comentario;
import com.proyecto.proyectojunior.model.Proyecto;
import com.proyecto.proyectojunior.model.RolEnProyecto;
import com.proyecto.proyectojunior.model.Tarea;
import com.proyecto.proyectojunior.model.Usuario;
import com.proyecto.proyectojunior.repository.ComentarioRepository;
import com.proyecto.proyectojunior.repository.TareaRepository;
import com.proyecto.proyectojunior.service.AccesoProyectoService.ProyectoConRol;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

    // PER-12: solo el administrador y los colaboradores pueden interactuar con el proyecto
@Service
public class ComentarioService {

    private static final String TAREA_NO_ENCONTRADA = "Tarea no encontrada";
    private static final String COMENTARIO_NO_ENCONTRADO = "Comentario no encontrado";

    private final ComentarioRepository comentarioRepository;
    private final TareaRepository tareaRepository;
    private final UsuarioService usuarioService;
    private final AccesoProyectoService accesoProyectoService;

    public ComentarioService(ComentarioRepository comentarioRepository,
                             TareaRepository tareaRepository,
                             UsuarioService usuarioService,
                             AccesoProyectoService accesoProyectoService) {
        this.comentarioRepository = comentarioRepository;
        this.tareaRepository = tareaRepository;
        this.usuarioService = usuarioService;
        this.accesoProyectoService = accesoProyectoService;
    }

    @Transactional
    public ComentarioResponse crear(String nombreAutenticado, Long idProyecto, Long idTarea,
                                    ComentarioRequest request) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoMiembro(idProyecto, usuario).proyecto();
        Tarea tarea = buscarTarea(idTarea, proyecto);

        Comentario comentario = new Comentario();
        comentario.setDescripcion(request.descripcion().trim());
        comentario.setTarea(tarea);
        comentario.setCreador(usuario);
        return ComentarioResponse.desde(comentarioRepository.save(comentario));
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponse> listar(String nombreAutenticado, Long idProyecto, Long idTarea) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerVisible(idProyecto, usuario).proyecto();
        Tarea tarea = buscarTarea(idTarea, proyecto);

        return comentarioRepository.findByTareaIdOrderByFechaCreacionAsc(tarea.getId())
                .stream()
                .map(ComentarioResponse::desde)
                .toList();
    }

    // PER-13: solo el autor edita su comentario, y solo mientras sea miembro del proyecto
    @Transactional
    public ComentarioResponse editar(String nombreAutenticado, Long idProyecto, Long idTarea,
                                     Long idComentario, ComentarioRequest request) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoMiembro(idProyecto, usuario).proyecto();
        Comentario comentario = buscarComentario(idComentario, idTarea, proyecto);

        if (!esAutor(comentario, usuario)) {
            throw new AccesoDenegadoException("Solo el autor puede editar su comentario");
        }

        comentario.setDescripcion(request.descripcion().trim());
        return ComentarioResponse.desde(comentario);
    }

    // PER-14: el autor, el administrador y el responsable de la tarea pueden eliminar
    @Transactional
    public void eliminar(String nombreAutenticado, Long idProyecto, Long idTarea, Long idComentario) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        ProyectoConRol acceso = accesoProyectoService.obtenerComoMiembro(idProyecto, usuario);
        Comentario comentario = buscarComentario(idComentario, idTarea, acceso.proyecto());

        boolean puedeEliminar = esAutor(comentario, usuario)
                || acceso.rol() == RolEnProyecto.ADMINISTRADOR
                || esResponsable(comentario.getTarea(), usuario);

        if (!puedeEliminar) {
            throw new AccesoDenegadoException(
                    "Solo podés eliminar tus propios comentarios, salvo que seas el administrador o el responsable de la tarea");
        }

        comentarioRepository.delete(comentario);
    }

    // PER-18: la tarea y el comentario se buscan dentro del proyecto indicado
    private Tarea buscarTarea(Long idTarea, Proyecto proyecto) {
        return tareaRepository.findByIdAndProyectoId(idTarea, proyecto.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(TAREA_NO_ENCONTRADA));
    }

    private Comentario buscarComentario(Long idComentario, Long idTarea, Proyecto proyecto) {
        return comentarioRepository
                .findByIdAndTareaIdAndTareaProyectoId(idComentario, idTarea, proyecto.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(COMENTARIO_NO_ENCONTRADO));
    }

    private boolean esAutor(Comentario comentario, Usuario usuario) {
        return comentario.getCreador().getId().equals(usuario.getId());
    }

    private boolean esResponsable(Tarea tarea, Usuario usuario) {
        return tarea.getResponsable() != null
                && tarea.getResponsable().getId().equals(usuario.getId());
    }
}