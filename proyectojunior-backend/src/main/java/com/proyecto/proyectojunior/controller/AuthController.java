package com.proyecto.proyectojunior.controller;

import com.proyecto.proyectojunior.dto.RegistroRequest;
import com.proyecto.proyectojunior.dto.UsuarioResponse;
import com.proyecto.proyectojunior.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

// Controlador para manejar las solicitudes de autenticación y registro de usuarios
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        UsuarioResponse respuesta = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // Devuelve el usuario con sesión iniciada; sin sesión responde 401
    @GetMapping("/yo")
    public UsuarioResponse yo(Principal principal) {
        return usuarioService.obtenerActual(principal.getName());
    }
}