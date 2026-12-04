package com.proyecto.proyectojunior.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

//borrado en cascada

import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tareas",
       uniqueConstraints = @UniqueConstraint(columnNames = {"id_proyecto", "nombre_tarea"}))
@Getter
@Setter
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_tarea", nullable = false, length = 100)
    private String nombreTarea;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_proyecto", nullable = false, updatable = false)
    private Proyecto proyecto;

    // Responsable de la tarea: puede ser nulo mientras no esté asignada
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario responsable;

    //Borrado en cascada: cuando se elimina una tarea se eliminan todos los comentarios asociados a ella
    @OneToMany(mappedBy = "tarea", cascade = CascadeType.REMOVE)
    private Set<Comentario> comentarios = new HashSet<>();

    //Borrado en cascada: cuando se elimina una tarea se eliminan todos los archivos asociados a ella
    @OneToMany(mappedBy = "tarea", cascade = CascadeType.REMOVE)
    private Set<Archivo> archivos = new HashSet<>();
}