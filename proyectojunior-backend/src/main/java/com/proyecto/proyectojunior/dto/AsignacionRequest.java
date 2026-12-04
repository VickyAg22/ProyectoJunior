package com.proyecto.proyectojunior.dto;

import jakarta.validation.constraints.NotBlank;

public record AsignacionRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        String nombreUsuario
) {}
