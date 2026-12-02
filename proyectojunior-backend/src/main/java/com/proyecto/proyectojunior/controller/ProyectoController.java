package com.proyecto.proyectojunior.controller;

import com.proyecto.proyectojunior.dto.ProyectoDetalleResponse;
import com.proyecto.proyectojunior.dto.ProyectoRequest;
import com.proyecto.proyectojunior.dto.ProyectoResponse;
import com.proyecto.proyectojunior.service.ProyectoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
// Controlador REST para manejar las solicitudes relacionadas con los proyectos, incluyendo creación, actualización, eliminación y obtención de detalles.
@RestController
@RequestMapping("/api/proyectos")
public class ProyectoController {

    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    @PostMapping
    public ResponseEntity<ProyectoResponse> crear(Principal principal,
                                                  @Valid @RequestBody ProyectoRequest request) {
        ProyectoResponse respuesta = proyectoService.crear(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping("/propios")
    public List<ProyectoResponse> listarPropios(Principal principal) {
        return proyectoService.listarPropios(principal.getName());
    }

    @GetMapping("/asociados")
    public List<ProyectoResponse> listarAsociados(Principal principal) {
        return proyectoService.listarAsociados(principal.getName());
    }

    @GetMapping("/{id}")
    public ProyectoDetalleResponse obtenerDetalle(Principal principal, @PathVariable Long id) {
        return proyectoService.obtenerDetalle(principal.getName(), id);
    }

    @PutMapping("/{id}")
    public ProyectoResponse actualizar(Principal principal, @PathVariable Long id,
                                       @Valid @RequestBody ProyectoRequest request) {
        return proyectoService.actualizar(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(Principal principal, @PathVariable Long id) {
        proyectoService.eliminar(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }
}