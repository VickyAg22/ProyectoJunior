package com.proyecto.proyectojunior.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComentarioRequest(
        @NotBlank(message = "El comentario no puede estar en blanco")
        @Size(max = 1000, message = "El comentario no puede superar los 1000 caracteres")
        String descripcion
) {}