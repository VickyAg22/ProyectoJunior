package com.proyecto.proyectojunior.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "archivos")
@Getter
@Setter
public class Archivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre con el que el usuario subió el archivo (solo para mostrarlo)
    @Column(name = "nombre_original", nullable = false)
    private String nombreOriginal;

    // Nombre con el que se guarda realmente en el disco (generado por el sistema)
    @Column(nullable = false)
    private String ruta;

    // Tipo del archivo, por ejemplo application/pdf o image/png
    @Column(nullable = false, length = 100)
    private String tipo;

    @Column(name = "fecha_subida", nullable = false, updatable = false)
    private LocalDateTime fechaSubida;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, updatable = false)
    private Usuario subidoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tarea", updatable = false)
    private Tarea tarea;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proyecto", updatable = false)
    private Proyecto proyecto;

    // Un archivo pertenece a una tarea o a un proyecto, pero nunca a ambos ni a ninguno
    @PrePersist
    private void antesDeGuardar() {
        if ((tarea == null) == (proyecto == null)) {
            throw new IllegalStateException(
                "Un archivo debe pertenecer a una tarea o a un proyecto, pero no a ambos");
        }
        fechaSubida = LocalDateTime.now();
    }
}