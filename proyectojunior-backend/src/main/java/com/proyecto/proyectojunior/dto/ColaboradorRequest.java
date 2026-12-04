package com.proyecto.proyectojunior.dto;

import jakarta.validation.constraints.NotBlank;

// DTO para representar la solicitud de agregar un colaborador a un proyecto
public record ColaboradorRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        String nombreUsuario
) {}