package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.exception.AccesoDenegadoException;
import com.proyecto.proyectojunior.exception.RecursoNoEncontradoException;
import com.proyecto.proyectojunior.model.EstadoPrivacidad;
import com.proyecto.proyectojunior.model.Proyecto;
import com.proyecto.proyectojunior.model.RolEnProyecto;
import com.proyecto.proyectojunior.model.Usuario;
import com.proyecto.proyectojunior.repository.ProyectoRepository;
import org.springframework.stereotype.Service;

/**
 * Decide qué rol tiene un usuario en un proyecto y qué puede hacer.
 * Se usa siempre desde servicios que ya tienen una transacción abierta.
 */
@Service
public class AccesoProyectoService {

    private static final String PROYECTO_NO_ENCONTRADO = "Proyecto no encontrado";

    public record ProyectoConRol(Proyecto proyecto, RolEnProyecto rol) {}

    private final ProyectoRepository proyectoRepository;

    public AccesoProyectoService(ProyectoRepository proyectoRepository) {
        this.proyectoRepository = proyectoRepository;
    }

    public RolEnProyecto rolEn(Proyecto proyecto, Usuario usuario) {
        if (proyecto.getAdministrador().getId().equals(usuario.getId())) {
            return RolEnProyecto.ADMINISTRADOR;
        }
        if (proyectoRepository.existsByIdAndColaboradoresId(proyecto.getId(), usuario.getId())) {
            return RolEnProyecto.COLABORADOR;
        }
        return RolEnProyecto.EXTERNO;
    }

    // PER-07 y PER-16: un externo solo ve proyectos públicos; los privados "no existen" para él
    public ProyectoConRol obtenerVisible(Long idProyecto, Usuario usuario) {
        Proyecto proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new RecursoNoEncontradoException(PROYECTO_NO_ENCONTRADO));

        RolEnProyecto rol = rolEn(proyecto, usuario);
        if (rol == RolEnProyecto.EXTERNO && proyecto.getEstadoPrivacidad() == EstadoPrivacidad.PRIVADO) {
            throw new RecursoNoEncontradoException(PROYECTO_NO_ENCONTRADO);
        }
        return new ProyectoConRol(proyecto, rol);
    }

    // PER-04 y PER-17: solo el administrador puede modificar el proyecto
    public Proyecto obtenerComoAdministrador(Long idProyecto, Usuario usuario) {
        ProyectoConRol acceso = obtenerVisible(idProyecto, usuario);

        if (acceso.rol() == RolEnProyecto.EXTERNO) {
            throw new AccesoDenegadoException("No sos miembro de este proyecto");
        }
        if (acceso.rol() == RolEnProyecto.COLABORADOR) {
            throw new AccesoDenegadoException("Solo el administrador del proyecto puede realizar esta acción");
        }
        return acceso.proyecto();
    }

    // PER-12: solo el administrador y los colaboradores pueden interactuar con el proyecto
    public ProyectoConRol obtenerComoMiembro(Long idProyecto, Usuario usuario) {
        ProyectoConRol acceso = obtenerVisible(idProyecto, usuario);
        if (acceso.rol() == RolEnProyecto.EXTERNO) {
            throw new AccesoDenegadoException("No sos miembro de este proyecto");
        }
        return acceso;
    }
}