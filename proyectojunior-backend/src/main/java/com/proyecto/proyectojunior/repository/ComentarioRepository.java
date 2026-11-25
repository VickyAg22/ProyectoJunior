package com.proyecto.proyectojunior.repository;

import com.proyecto.proyectojunior.model.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    List<Comentario> findByTareaIdOrderByFechaCreacionAsc(Long idTarea);

    // Busca el comentario solo si pertenece a esa tarea y esa tarea a ese proyecto (regla PER-18)
    Optional<Comentario> findByIdAndTareaIdAndTareaProyectoId(Long id, Long idTarea, Long idProyecto);
}