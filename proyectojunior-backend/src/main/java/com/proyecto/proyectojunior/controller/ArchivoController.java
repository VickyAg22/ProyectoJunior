package com.proyecto.proyectojunior.controller;

import com.proyecto.proyectojunior.dto.ArchivoResponse;
import com.proyecto.proyectojunior.service.ArchivoService;
import com.proyecto.proyectojunior.service.ArchivoService.Descarga;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;

// Controlador REST para manejar las solicitudes relacionadas con archivos, incluyendo subir, listar, descargar y eliminar archivos asociados a tareas y proyectos.
@RestController
@RequestMapping("/api/proyectos/{idProyecto}/tareas/{idTarea}/archivos")
public class ArchivoController {

    private final ArchivoService archivoService;

    public ArchivoController(ArchivoService archivoService) {
        this.archivoService = archivoService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArchivoResponse> subir(Principal principal,
                                                 @PathVariable Long idProyecto,
                                                 @PathVariable Long idTarea,
                                                 @RequestParam("archivo") MultipartFile archivo) {
        ArchivoResponse respuesta = archivoService.subir(principal.getName(), idProyecto, idTarea, archivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping
    public List<ArchivoResponse> listar(Principal principal,
                                        @PathVariable Long idProyecto,
                                        @PathVariable Long idTarea) {
        return archivoService.listar(principal.getName(), idProyecto, idTarea);
    }

    @GetMapping("/{idArchivo}/descargar")
    public ResponseEntity<Resource> descargar(Principal principal,
                                              @PathVariable Long idProyecto,
                                              @PathVariable Long idTarea,
                                              @PathVariable Long idArchivo) {
        Descarga descarga = archivoService.descargar(principal.getName(), idProyecto, idTarea, idArchivo);
        ContentDisposition adjunto = ContentDisposition.attachment()
                .filename(descarga.nombreOriginal(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, adjunto.toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(descarga.recurso());
    }

    @DeleteMapping("/{idArchivo}")
    public ResponseEntity<Void> eliminar(Principal principal,
                                         @PathVariable Long idProyecto,
                                         @PathVariable Long idTarea,
                                         @PathVariable Long idArchivo) {
        archivoService.eliminar(principal.getName(), idProyecto, idTarea, idArchivo);
        return ResponseEntity.noContent().build();
    }
}