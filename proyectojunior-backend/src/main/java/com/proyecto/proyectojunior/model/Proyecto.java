package com.proyecto.proyectojunior.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

//Borrado en cascada
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;

@Entity
@Table(name = "proyectos",
       uniqueConstraints = @UniqueConstraint(columnNames = {"id_creador", "nombre_proyecto"}))
@Getter
@Setter
public class Proyecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_proyecto", nullable = false, length = 100)
    private String nombreProyecto;

    @Column(length = 500)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_privacidad", nullable = false)
    private EstadoPrivacidad estadoPrivacidad = EstadoPrivacidad.PRIVADO;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_creador", nullable = false, updatable = false)
    private Usuario creador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_administrador", nullable = false)
    private Usuario administrador;

    @ManyToMany
    @JoinTable(name = "usuario_proyecto",
               joinColumns = @JoinColumn(name = "id_proyecto"),
               inverseJoinColumns = @JoinColumn(name = "id_usuario"))
    private Set<Usuario> colaboradores = new HashSet<>();
    //Borrado en cascada para eliminar tareas asociadas al proyecto cuando se elimina el proyecto
    @OneToMany(mappedBy = "proyecto", cascade = CascadeType.REMOVE)
    private Set<Tarea> tareas = new HashSet<>();

    //Borrado en cascada para eliminar archivos asociados al proyecto cuando se elimina el proyecto
    @OneToMany(mappedBy = "proyecto", cascade = CascadeType.REMOVE)
    private Set<Archivo> archivos = new HashSet<>();

    // Registra la fecha y hora de creación automáticamente al insertar
    @PrePersist
    private void registrarFechaCreacion() {
        fechaCreacion = LocalDateTime.now();
    }
}