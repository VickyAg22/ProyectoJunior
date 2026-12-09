package com.proyecto.proyectojunior.dto;

import com.proyecto.proyectojunior.model.Archivo;

import java.time.LocalDateTime;
// DTO para representar la respuesta de un archivo subido, incluyendo información relevante como el nombre original, tipo, fecha de subida y el usuario que lo subió.
public record ArchivoResponse(
        Long id,
        String nombreOriginal,
        String tipo,
        LocalDateTime fechaSubida,
        String subidoPor
) {
// Convierte un objeto Archivo en un ArchivoResponse para enviar al cliente.
    public static ArchivoResponse desde(Archivo archivo) {
        return new ArchivoResponse(
                archivo.getId(),
                archivo.getNombreOriginal(),
                archivo.getTipo(),
                archivo.getFechaSubida(),
                archivo.getSubidoPor().getNombreUsuario());
    }
}