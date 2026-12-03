package com.proyecto.proyectojunior.dto;

import com.proyecto.proyectojunior.model.Comentario;

import java.time.LocalDateTime;

public record ComentarioResponse(
        Long id,
        String descripcion,
        LocalDateTime fechaCreacion,
        String creador
) {

    public static ComentarioResponse desde(Comentario comentario) {
        return new ComentarioResponse(
                comentario.getId(),
                comentario.getDescripcion(),
                comentario.getFechaCreacion(),
                comentario.getCreador().getNombreUsuario());
    }
}