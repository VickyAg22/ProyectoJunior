package com.proyecto.proyectojunior.dto;

import com.proyecto.proyectojunior.model.EstadoPrivacidad;
import com.proyecto.proyectojunior.model.Proyecto;
import com.proyecto.proyectojunior.model.RolEnProyecto;
import com.proyecto.proyectojunior.model.Usuario;

import java.time.LocalDateTime;
import java.util.List;
// DTO para la respuesta de detalle de un proyecto, incluyendo el rol del usuario en el proyecto
public record ProyectoDetalleResponse(
        Long id,
        String nombreProyecto,
        String descripcion,
        EstadoPrivacidad estadoPrivacidad,
        LocalDateTime fechaCreacion,
        String creador,
        String administrador,
        List<String> colaboradores,
        RolEnProyecto rolUsuario
) {

    public static ProyectoDetalleResponse desde(Proyecto proyecto, RolEnProyecto rol) {
        List<String> colaboradores = proyecto.getColaboradores().stream()
                .map(Usuario::getNombreUsuario)
                .sorted()
                .toList();

        return new ProyectoDetalleResponse(
                proyecto.getId(),
                proyecto.getNombreProyecto(),
                proyecto.getDescripcion(),
                proyecto.getEstadoPrivacidad(),
                proyecto.getFechaCreacion(),
                proyecto.getCreador().getNombreUsuario(),
                proyecto.getAdministrador().getNombreUsuario(),
                colaboradores,
                rol);
    }
}