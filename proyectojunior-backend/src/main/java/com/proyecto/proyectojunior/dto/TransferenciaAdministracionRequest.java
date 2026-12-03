package com.proyecto.proyectojunior.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// DTO para la solicitud de transferencia de administración de un proyecto
public record TransferenciaAdministracionRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        String nombreUsuario,

        @NotNull(message = "Indicá si querés permanecer como colaborador")
        Boolean permanecerComoColaborador
) {}