package com.proyecto.proyectojunior.repository;

import com.proyecto.proyectojunior.model.Tarea;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    boolean existsByProyectoIdAndNombreTarea(Long idProyecto, String nombreTarea);

    @EntityGraph(attributePaths = "responsable")
    List<Tarea> findByProyectoIdOrderByIdAsc(Long idProyecto);

    // Busca la tarea solo si pertenece a ese proyecto (regla PER-18)
    Optional<Tarea> findByIdAndProyectoId(Long id, Long idProyecto);

    // Sirve para comprobar si un colaborador está libre de tareas antes de quitarlo
    boolean existsByProyectoIdAndResponsableId(Long idProyecto, Long idUsuario);
}