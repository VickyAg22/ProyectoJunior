package com.proyecto.proyectojunior.controller;

import com.proyecto.proyectojunior.dto.ColaboradorRequest;
import com.proyecto.proyectojunior.dto.ProyectoDetalleResponse;
import com.proyecto.proyectojunior.dto.TransferenciaAdministracionRequest;
import com.proyecto.proyectojunior.service.ColaboradorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

// Controlador REST para manejar las solicitudes relacionadas con los colaboradores de un proyecto
@RestController
@RequestMapping("/api/proyectos/{idProyecto}")
public class ColaboradorController {

    private final ColaboradorService colaboradorService;

    // Constructor para inyectar la dependencia del servicio de colaboradores
    public ColaboradorController(ColaboradorService colaboradorService) {
        this.colaboradorService = colaboradorService;
    }
    // Endpoint para agregar un colaborador a un proyecto
    @PostMapping("/colaboradores")
    public ResponseEntity<ProyectoDetalleResponse> agregar(Principal principal,
                                                           @PathVariable Long idProyecto,
                                                           @Valid @RequestBody ColaboradorRequest request) {
        ProyectoDetalleResponse respuesta =
                colaboradorService.agregar(principal.getName(), idProyecto, request.nombreUsuario());
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
    // Endpoint para quitar un colaborador de un proyecto
    @DeleteMapping("/colaboradores/{nombreUsuario}")
    public ProyectoDetalleResponse quitar(Principal principal,
                                          @PathVariable Long idProyecto,
                                          @PathVariable String nombreUsuario) {
        return colaboradorService.quitar(principal.getName(), idProyecto, nombreUsuario);
    }
    // Endpoint para transferir la administración de un proyecto a otro usuario
    @PutMapping("/administrador")
    public ResponseEntity<Void> transferirAdministracion(
            Principal principal,
            @PathVariable Long idProyecto,
            @Valid @RequestBody TransferenciaAdministracionRequest request) {
        colaboradorService.transferirAdministracion(principal.getName(), idProyecto, request);
        return ResponseEntity.noContent().build();
    }
}