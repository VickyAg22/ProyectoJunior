package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.dto.ProyectoRequest;
import com.proyecto.proyectojunior.dto.ProyectoResponse;
import com.proyecto.proyectojunior.exception.ConflictoException;
import com.proyecto.proyectojunior.exception.RecursoNoEncontradoException;
import com.proyecto.proyectojunior.model.Proyecto;
import com.proyecto.proyectojunior.model.Usuario;
import com.proyecto.proyectojunior.repository.ProyectoRepository;
import com.proyecto.proyectojunior.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProyectoService {

    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;

    public ProyectoService(ProyectoRepository proyectoRepository, UsuarioRepository usuarioRepository) {
        this.proyectoRepository = proyectoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public ProyectoResponse crear(String nombreUsuarioAutenticado, ProyectoRequest request) {
        Usuario usuario = obtenerUsuario(nombreUsuarioAutenticado);
        String nombre = request.nombreProyecto().trim();

        if (proyectoRepository.existsByCreadorIdAndNombreProyecto(usuario.getId(), nombre)) {
            throw new ConflictoException("El usuario ya tiene un proyecto existente con ese nombre");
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
        Usuario usuario = obtenerUsuario(nombreUsuarioAutenticado);
        return proyectoRepository.findByAdministradorIdOrderByFechaCreacionAsc(usuario.getId())
                .stream()
                .map(ProyectoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponse> listarAsociados(String nombreUsuarioAutenticado) {
        Usuario usuario = obtenerUsuario(nombreUsuarioAutenticado);
        return proyectoRepository.findByColaboradoresIdOrderByFechaCreacionAsc(usuario.getId())
                .stream()
                .map(ProyectoResponse::desde)
                .toList();
    }

    private Usuario obtenerUsuario(String nombreUsuario) {
        return usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
}