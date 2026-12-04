package com.proyecto.proyectojunior.dto;

import com.proyecto.proyectojunior.model.EstadoPrivacidad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProyectoRequest(

        @NotBlank(message = "El nombre del proyecto es obligatorio")
        @Size(max = 100, message = "El nombre del proyecto no puede superar los 100 caracteres")
        String nombreProyecto,

        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        @Pattern(regexp = "(?s).*\\S.*", message = "La descripción no puede estar en blanco")
        String descripcion,

        EstadoPrivacidad estadoPrivacidad
) {}