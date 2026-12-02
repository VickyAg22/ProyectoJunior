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

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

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
}