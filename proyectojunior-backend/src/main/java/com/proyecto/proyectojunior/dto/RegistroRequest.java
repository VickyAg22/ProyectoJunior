package com.proyecto.proyectojunior.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroRequest(

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 50, message = "El nombre de usuario no puede superar los 50 caracteres")
        @Pattern(regexp = "\\S+", message = "El nombre de usuario no puede contener espacios")
        String nombreUsuario,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 100, message = "El email no puede superar los 100 caracteres")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
        @Pattern(regexp = "^(?=\\S+$)(?=.*\\d)(?=.*[A-Z])(?=.*\\p{Punct}).+$",
                 message = "La contraseña debe tener un número, una mayúscula, un carácter especial y no contener espacios")
        String contrasena
) {}