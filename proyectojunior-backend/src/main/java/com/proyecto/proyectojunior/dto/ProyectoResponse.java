package com.proyecto.proyectojunior.dto;

import com.proyecto.proyectojunior.model.EstadoPrivacidad;
import com.proyecto.proyectojunior.model.Proyecto;

import java.time.LocalDateTime;

public record ProyectoResponse(
        Long id,
        String nombreProyecto,
        String descripcion,
        EstadoPrivacidad estadoPrivacidad,
        LocalDateTime fechaCreacion,
        String creador,
        String administrador
) {

    public static ProyectoResponse desde(Proyecto proyecto) {
        return new ProyectoResponse(
                proyecto.getId(),
                proyecto.getNombreProyecto(),
                proyecto.getDescripcion(),
                proyecto.getEstadoPrivacidad(),
                proyecto.getFechaCreacion(),
                proyecto.getCreador().getNombreUsuario(),
                proyecto.getAdministrador().getNombreUsuario());
    }
}