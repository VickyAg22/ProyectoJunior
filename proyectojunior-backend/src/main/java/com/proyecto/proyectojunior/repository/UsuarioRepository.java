package com.proyecto.proyectojunior.repository;

import com.proyecto.proyectojunior.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Las búsquedas ignoran mayúsculas: los nombres y emails se guardan en minúsculas
    Optional<Usuario> findByNombreUsuarioIgnoreCase(String nombreUsuario);

    boolean existsByNombreUsuarioIgnoreCase(String nombreUsuario);

    boolean existsByEmailIgnoreCase(String email);
    // Devuelve los primeros 10 usuarios cuyo nombre de usuario contiene el texto dado, ignorando mayúsculas y ordenados alfabéticamente
    List<Usuario> findTop10ByNombreUsuarioContainingIgnoreCaseOrderByNombreUsuarioAsc(String texto);
}