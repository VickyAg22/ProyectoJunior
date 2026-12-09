package com.proyecto.proyectojunior.repository;

import com.proyecto.proyectojunior.model.Archivo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
// Repositorio para manejar las operaciones de persistencia de la entidad Archivo, incluyendo consultas personalizadas para obtener archivos por tarea o proyecto.
public interface ArchivoRepository extends JpaRepository<Archivo, Long> {
    // Obtiene todos los archivos de una tarea específica, ordenados por fecha de subida ascendente, incluyendo la información del usuario que subió cada archivo.
    @EntityGraph(attributePaths = "subidoPor")
    List<Archivo> findByTareaIdOrderByFechaSubidaAsc(Long idTarea);

    List<Archivo> findByProyectoIdOrderByFechaSubidaAsc(Long idProyecto);

    // Todos los archivos de las tareas de un proyecto
    List<Archivo> findByTareaProyectoId(Long idProyecto);

    // Regla PER-18: el archivo debe pertenecer a esa tarea y esa tarea a ese proyecto
    Optional<Archivo> findByIdAndTareaIdAndTareaProyectoId(Long id, Long idTarea, Long idProyecto);

    Optional<Archivo> findByIdAndProyectoId(Long id, Long idProyecto);
}