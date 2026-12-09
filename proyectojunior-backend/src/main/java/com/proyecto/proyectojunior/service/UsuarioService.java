package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.dto.RegistroRequest;
import com.proyecto.proyectojunior.dto.UsuarioResponse;
import com.proyecto.proyectojunior.exception.ConflictoException;
import com.proyecto.proyectojunior.model.Usuario;
import com.proyecto.proyectojunior.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.proyectojunior.exception.RecursoNoEncontradoException;

import java.util.List;

// Servicio para manejar la lógica de negocio relacionada con los usuarios
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    // Constructor para inyectar las dependencias necesarias
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }
    // Método para registrar un nuevo usuario, verificando que el nombre de usuario y el email no existan previamente
    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByNombreUsuarioIgnoreCase(request.nombreUsuario())) {
            throw new ConflictoException("Nombre de usuario existente");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictoException("El email ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(request.nombreUsuario());
        usuario.setEmail(request.email());
        usuario.setContrasena(passwordEncoder.encode(request.contrasena()));

        Usuario guardado = usuarioRepository.save(usuario);
        return new UsuarioResponse(guardado.getId(), guardado.getNombreUsuario(), guardado.getEmail());
    }
    // método para obtener un usuario por su nombre de usuario, lanzando una excepción si no se encuentra
    @Transactional(readOnly = true)
    public Usuario obtenerPorNombreUsuario(String nombreUsuario) {
        return usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    // PER-19: el buscador devuelve solo nombres de usuario, nunca el email
    @Transactional(readOnly = true)
    public List<String> buscarNombres(String texto) {
        String consulta = texto == null ? "" : texto.trim();
        if (consulta.length() < 2) {
            return List.of();
        }
        return usuarioRepository
                .findTop10ByNombreUsuarioContainingIgnoreCaseOrderByNombreUsuarioAsc(consulta)
                .stream()
                .map(Usuario::getNombreUsuario)
                .toList();
    }
    // Método para obtener la información del usuario actual por su nombre de usuario, devolviendo un objeto UsuarioResponse
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerActual(String nombreUsuario) {
        Usuario usuario = obtenerPorNombreUsuario(nombreUsuario);
        return new UsuarioResponse(usuario.getId(), usuario.getNombreUsuario(), usuario.getEmail());
    }
}