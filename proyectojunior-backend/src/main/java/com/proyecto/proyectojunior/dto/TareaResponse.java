package com.proyecto.proyectojunior.dto;

import com.proyecto.proyectojunior.model.Tarea;

public record TareaResponse(
        Long id,
        String nombreTarea,
        String descripcion,
        String responsable
) {

    public static TareaResponse desde(Tarea tarea) {
        String responsable = tarea.getResponsable() != null
                ? tarea.getResponsable().getNombreUsuario()
                : null;
        return new TareaResponse(tarea.getId(), tarea.getNombreTarea(), tarea.getDescripcion(), responsable);
    }
}