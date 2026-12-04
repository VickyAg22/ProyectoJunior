package com.proyecto.proyectojunior.repository;

import com.proyecto.proyectojunior.model.Proyecto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {

    boolean existsByCreadorIdAndNombreProyecto(Long idCreador, String nombreProyecto);
    boolean existsByIdAndColaboradoresId(Long id, Long idUsuario);
    
    @EntityGraph(attributePaths = {"creador", "administrador"})
    List<Proyecto> findByAdministradorIdOrderByFechaCreacionAsc(Long idAdministrador);

    @EntityGraph(attributePaths = {"creador", "administrador"})
    List<Proyecto> findByColaboradoresIdOrderByFechaCreacionAsc(Long idColaborador);

    
}