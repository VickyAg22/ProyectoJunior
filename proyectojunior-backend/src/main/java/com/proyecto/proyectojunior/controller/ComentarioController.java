package com.proyecto.proyectojunior.controller;

import com.proyecto.proyectojunior.dto.ComentarioRequest;
import com.proyecto.proyectojunior.dto.ComentarioResponse;
import com.proyecto.proyectojunior.service.ComentarioService;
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

// PER-12: solo el administrador y los colaboradores pueden interactuar con el proyecto
@RestController
@RequestMapping("/api/proyectos/{idProyecto}/tareas/{idTarea}/comentarios")
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }
    
    @PostMapping
    public ResponseEntity<ComentarioResponse> crear(Principal principal,
                                                    @PathVariable Long idProyecto,
                                                    @PathVariable Long idTarea,
                                                    @Valid @RequestBody ComentarioRequest request) {
        ComentarioResponse respuesta =
                comentarioService.crear(principal.getName(), idProyecto, idTarea, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping
    public List<ComentarioResponse> listar(Principal principal,
                                           @PathVariable Long idProyecto,
                                           @PathVariable Long idTarea) {
        return comentarioService.listar(principal.getName(), idProyecto, idTarea);
    }

    @PutMapping("/{idComentario}")
    public ComentarioResponse editar(Principal principal,
                                     @PathVariable Long idProyecto,
                                     @PathVariable Long idTarea,
                                     @PathVariable Long idComentario,
                                     @Valid @RequestBody ComentarioRequest request) {
        return comentarioService.editar(principal.getName(), idProyecto, idTarea, idComentario, request);
    }

    @DeleteMapping("/{idComentario}")
    public ResponseEntity<Void> eliminar(Principal principal,
                                         @PathVariable Long idProyecto,
                                         @PathVariable Long idTarea,
                                         @PathVariable Long idComentario) {
        comentarioService.eliminar(principal.getName(), idProyecto, idTarea, idComentario);
        return ResponseEntity.noContent().build();
    }
}