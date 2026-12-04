package com.proyecto.proyectojunior.controller;

import com.proyecto.proyectojunior.dto.AsignacionRequest;
import com.proyecto.proyectojunior.dto.TareaRequest;
import com.proyecto.proyectojunior.dto.TareaResponse;
import com.proyecto.proyectojunior.service.TareaService;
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

@RestController
@RequestMapping("/api/proyectos/{idProyecto}/tareas")
public class TareaController {

    private final TareaService tareaService;

    public TareaController(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    @PostMapping
    public ResponseEntity<TareaResponse> crear(Principal principal,
                                               @PathVariable Long idProyecto,
                                               @Valid @RequestBody TareaRequest request) {
        TareaResponse respuesta = tareaService.crear(principal.getName(), idProyecto, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping
    public List<TareaResponse> listar(Principal principal, @PathVariable Long idProyecto) {
        return tareaService.listar(principal.getName(), idProyecto);
    }

    @GetMapping("/{idTarea}")
    public TareaResponse obtener(Principal principal,
                                 @PathVariable Long idProyecto,
                                 @PathVariable Long idTarea) {
        return tareaService.obtener(principal.getName(), idProyecto, idTarea);
    }

    @PutMapping("/{idTarea}")
    public TareaResponse actualizar(Principal principal,
                                    @PathVariable Long idProyecto,
                                    @PathVariable Long idTarea,
                                    @Valid @RequestBody TareaRequest request) {
        return tareaService.actualizar(principal.getName(), idProyecto, idTarea, request);
    }

    @DeleteMapping("/{idTarea}")
    public ResponseEntity<Void> eliminar(Principal principal,
                                         @PathVariable Long idProyecto,
                                         @PathVariable Long idTarea) {
        tareaService.eliminar(principal.getName(), idProyecto, idTarea);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{idTarea}/responsable")
    public TareaResponse asignar(Principal principal,
                                 @PathVariable Long idProyecto,
                                 @PathVariable Long idTarea,
                                 @Valid @RequestBody AsignacionRequest request) {
        return tareaService.asignar(principal.getName(), idProyecto, idTarea, request.nombreUsuario());
    }

    @DeleteMapping("/{idTarea}/responsable")
    public TareaResponse quitarAsignacion(Principal principal,
                                          @PathVariable Long idProyecto,
                                          @PathVariable Long idTarea) {
        return tareaService.quitarAsignacion(principal.getName(), idProyecto, idTarea);
    }
}