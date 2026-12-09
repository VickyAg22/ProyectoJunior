package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.dto.ProyectoDetalleResponse;
import com.proyecto.proyectojunior.dto.ProyectoRequest;
import com.proyecto.proyectojunior.dto.ProyectoResponse;
import com.proyecto.proyectojunior.exception.ConflictoException;
import com.proyecto.proyectojunior.model.Proyecto;
import com.proyecto.proyectojunior.model.Usuario;
import com.proyecto.proyectojunior.repository.ProyectoRepository;
import com.proyecto.proyectojunior.service.AccesoProyectoService.ProyectoConRol;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Servicio para manejar la lógica de negocio relacionada con los proyectos, incluyendo creación, actualización, eliminación y obtención de detalles.
@Service
public class ProyectoService {

    private static final String NOMBRE_DUPLICADO =
            "El usuario ya tiene un proyecto existente con ese nombre";

    private final ProyectoRepository proyectoRepository;
    private final UsuarioService usuarioService;
    private final AccesoProyectoService accesoProyectoService;
    private final ArchivoService archivoService;

    public ProyectoService(ProyectoRepository proyectoRepository,
                           UsuarioService usuarioService,
                           AccesoProyectoService accesoProyectoService,
                           ArchivoService archivoService) {
        this.proyectoRepository = proyectoRepository;
        this.usuarioService = usuarioService;
        this.accesoProyectoService = accesoProyectoService;
        this.archivoService = archivoService;
    }

    @Transactional
    public ProyectoResponse crear(String nombreUsuarioAutenticado, ProyectoRequest request) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreUsuarioAutenticado);
        String nombre = request.nombreProyecto().trim();

        if (proyectoRepository.existsByCreadorIdAndNombreProyecto(usuario.getId(), nombre)) {
            throw new ConflictoException(NOMBRE_DUPLICADO);
        }

        Proyecto proyecto = new Proyecto();
        proyecto.setNombreProyecto(nombre);
        proyecto.setDescripcion(request.descripcion());
        if (request.estadoPrivacidad() != null) {
            proyecto.setEstadoPrivacidad(request.estadoPrivacidad());
        }
        proyecto.setCreador(usuario);
        proyecto.setAdministrador(usuario);

        return ProyectoResponse.desde(proyectoRepository.save(proyecto));
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponse> listarPropios(String nombreUsuarioAutenticado) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreUsuarioAutenticado);
        return proyectoRepository.findByAdministradorIdOrderByFechaCreacionAsc(usuario.getId())
                .stream()
                .map(ProyectoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponse> listarAsociados(String nombreUsuarioAutenticado) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreUsuarioAutenticado);
        return proyectoRepository.findByColaboradoresIdOrderByFechaCreacionAsc(usuario.getId())
                .stream()
                .map(ProyectoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProyectoDetalleResponse obtenerDetalle(String nombreUsuarioAutenticado, Long idProyecto) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreUsuarioAutenticado);
        ProyectoConRol acceso = accesoProyectoService.obtenerVisible(idProyecto, usuario);
        return ProyectoDetalleResponse.desde(acceso.proyecto(), acceso.rol());
    }

    @Transactional
    public ProyectoResponse actualizar(String nombreUsuarioAutenticado, Long idProyecto,
                                       ProyectoRequest request) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreUsuarioAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, usuario);
        String nuevoNombre = request.nombreProyecto().trim();

        boolean cambioNombre = !nuevoNombre.equals(proyecto.getNombreProyecto());
        if (cambioNombre && proyectoRepository.existsByCreadorIdAndNombreProyecto(
                proyecto.getCreador().getId(), nuevoNombre)) {
            throw new ConflictoException(NOMBRE_DUPLICADO);
        }

        proyecto.setNombreProyecto(nuevoNombre);
        proyecto.setDescripcion(request.descripcion());
        if (request.estadoPrivacidad() != null) {
            proyecto.setEstadoPrivacidad(request.estadoPrivacidad());
        }
        return ProyectoResponse.desde(proyecto);
    }

    @Transactional
    public void eliminar(String nombreUsuarioAutenticado, Long idProyecto) {
        Usuario usuario = usuarioService.obtenerPorNombreUsuario(nombreUsuarioAutenticado);
        Proyecto proyecto = accesoProyectoService.obtenerComoAdministrador(idProyecto, usuario);
        archivoService.programarBorradoDeProyecto(proyecto.getId());
        proyectoRepository.delete(proyecto);
    }
}