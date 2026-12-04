package com.proyecto.proyectojunior.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TareaRequest(

        @NotBlank(message = "El nombre de la tarea es obligatorio")
        @Size(max = 100, message = "El nombre de la tarea no puede superar los 100 caracteres")
        String nombreTarea,

        @NotBlank(message = "La descripción de la tarea es obligatoria")
        @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
        String descripcion
) {}