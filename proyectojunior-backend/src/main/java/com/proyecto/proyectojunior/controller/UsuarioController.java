package com.proyecto.proyectojunior.controller;

import com.proyecto.proyectojunior.service.UsuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controlador REST para manejar las solicitudes relacionadas con los usuarios
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/buscar")
    public List<String> buscar(@RequestParam(defaultValue = "") String texto) {
        return usuarioService.buscarNombres(texto);
    }
}