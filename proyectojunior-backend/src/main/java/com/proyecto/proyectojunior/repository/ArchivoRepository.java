package com.proyecto.proyectojunior.repository;

import com.proyecto.proyectojunior.model.Archivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArchivoRepository extends JpaRepository<Archivo, Long> {

    List<Archivo> findByTareaIdOrderByFechaSubidaAsc(Long idTarea);

    List<Archivo> findByProyectoIdOrderByFechaSubidaAsc(Long idProyecto);

    // Regla PER-18: el archivo debe pertenecer a esa tarea y esa tarea a ese proyecto
    Optional<Archivo> findByIdAndTareaIdAndTareaProyectoId(Long id, Long idTarea, Long idProyecto);

    // Regla PER-18 para archivos que pertenecen directamente al proyecto
    Optional<Archivo> findByIdAndProyectoId(Long id, Long idProyecto);
}