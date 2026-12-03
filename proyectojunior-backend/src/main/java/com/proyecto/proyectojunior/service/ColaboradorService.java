package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.dto.ProyectoDetalleResponse;
import com.proyecto.proyectojunior.dto.TransferenciaAdministracionRequest;
import com.proyecto.proyectojunior.exception.ConflictoException;
import com.proyecto.proyectojunior.exception.RecursoNoEncontradoException;
import com.proyecto.proyectojunior.model.Proyecto;
import com.proyecto.proyectojunior.model.RolEnProyecto;
import com.proyecto.proyectojunior.model.Usuario;
import com.proyecto.proyectojunior.repository.TareaRepository;
import com.proyecto.proyectojunior.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Servicio para manejar la lógica relacionada con los colaboradores de un proyecto
@Service
public class ColaboradorService {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final AccesoProyectoService accesoProyectoService;
    private final TareaRepository tareaRepository;

    public ColaboradorService(UsuarioService usuarioService,
                              UsuarioRepository usuarioRepository,
                              AccesoProyectoService accesoProyectoService,
                              TareaRepository tareaRepository) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.accesoProyectoService = accesoProyectoService;
        this.tareaRepository = tareaRepository;
    }
    // Método para agregar un colaborador a un proyecto, verificando que el usuario autenticado sea el administrador y que el colaborador no sea ya administrador o colaborador
    @Transactional
    public ProyectoDetalleResponse agregar(String nombreAutenticado, Long idProyecto,
                                           String nombreColaborador) {
        Usuario administrador = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, administrador);
        Usuario nuevo = buscarUsuarioExistente(nombreColaborador);

        if (esAdministrador(proyecto, nuevo)) {
            throw new ConflictoException("El usuario ya es el administrador del proyecto");
        }
        if (esColaborador(proyecto, nuevo)) {
            throw new ConflictoException("El usuario ya es colaborador del proyecto");
        }

        proyecto.getColaboradores().add(nuevo);
        return ProyectoDetalleResponse.desde(proyecto, RolEnProyecto.ADMINISTRADOR);
    }
    // Método para quitar un colaborador de un proyecto, verificando que el usuario autenticado sea el administrador y que el colaborador no tenga tareas asignadas
    @Transactional
    public ProyectoDetalleResponse quitar(String nombreAutenticado, Long idProyecto,
                                          String nombreColaborador) {
        Usuario administrador = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, administrador);
        Usuario colaborador = buscarUsuarioExistente(nombreColaborador);

        if (!esColaborador(proyecto, colaborador)) {
            throw new RecursoNoEncontradoException("El usuario no es colaborador de este proyecto");
        }
        if (tareaRepository.existsByProyectoIdAndResponsableId(proyecto.getId(), colaborador.getId())) {
            throw new ConflictoException(
                    "El colaborador tiene tareas asignadas; quitá su asignación antes de eliminarlo del proyecto");
        }

        proyecto.getColaboradores().removeIf(c -> c.getId().equals(colaborador.getId()));
        return ProyectoDetalleResponse.desde(proyecto, RolEnProyecto.ADMINISTRADOR);
    }

    // Cubre "asignar administración" (permanecerComoColaborador = true)
    // y "abandonar proyecto" (permanecerComoColaborador = false)
    @Transactional
    public void transferirAdministracion(String nombreAutenticado, Long idProyecto,
                                         TransferenciaAdministracionRequest request) {
        Usuario actual = usuarioService.obtenerPorNombreUsuario(nombreAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, actual);
        Usuario nuevo = buscarUsuarioExistente(request.nombreUsuario());

        if (!esColaborador(proyecto, nuevo)) {
            throw new ConflictoException(
                    "La administración solo puede transferirse a un colaborador del proyecto");
        }
        if (tareaRepository.existsByProyectoIdAndResponsableId(proyecto.getId(), nuevo.getId())) {
            throw new ConflictoException(
                    "El colaborador seleccionado tiene tareas asignadas; quitá su asignación antes de transferirle la administración");
        }

        proyecto.getColaboradores().removeIf(c -> c.getId().equals(nuevo.getId()));
        proyecto.setAdministrador(nuevo);
        if (request.permanecerComoColaborador()) {
            proyecto.getColaboradores().add(actual);
        }
    }
    // Método auxiliar para buscar un usuario existente por su nombre de usuario, lanzando una excepción si no se encuentra
    private Usuario buscarUsuarioExistente(String nombreUsuario) {
        return usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("El nombre de usuario no existe"));
    }
    // Métodos auxiliares para verificar si un usuario es administrador o colaborador de un proyecto
    private boolean esAdministrador(Proyecto proyecto, Usuario usuario) {
        return proyecto.getAdministrador().getId().equals(usuario.getId());
    }
    // Método auxiliar para verificar si un usuario es colaborador de un proyecto
    private boolean esColaborador(Proyecto proyecto, Usuario usuario) {
        return proyecto.getColaboradores().stream()
                .anyMatch(c -> c.getId().equals(usuario.getId()));
    }
}