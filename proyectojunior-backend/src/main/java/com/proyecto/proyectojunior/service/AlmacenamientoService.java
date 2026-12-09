package com.proyecto.proyectojunior.service;

import com.proyecto.proyectojunior.exception.RecursoNoEncontradoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

// Servicio para manejar el almacenamiento de archivos en el sistema de archivos local.
@Service
public class AlmacenamientoService {

    private static final Logger log = LoggerFactory.getLogger(AlmacenamientoService.class);

    private final Path directorio;

    public AlmacenamientoService(@Value("${app.almacenamiento.directorio}") String directorio) {
        this.directorio = Paths.get(directorio).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.directorio);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear la carpeta de archivos: " + this.directorio, e);
        }
    }

    // Guarda el archivo con un nombre generado por el sistema y devuelve ese nombre
    public String guardar(MultipartFile archivo, String extension) {
        String nombre = UUID.randomUUID() + "." + extension;
        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, resolver(nombre), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo", e);
        }
        return nombre;
    }

    public Resource cargar(String nombre) {
        Path ruta = resolver(nombre);
        if (!Files.isReadable(ruta)) {
            throw new RecursoNoEncontradoException("Archivo no encontrado");
        }
        return new FileSystemResource(ruta);
    }

    public void eliminar(String nombre) {
        try {
            Files.deleteIfExists(resolver(nombre));
        } catch (IOException e) {
            log.warn("No se pudo eliminar el archivo {}", nombre, e);
        }
    }

    // Borra los archivos del disco solo si la transacción de la base de datos se confirma
    public void eliminarTrasCommit(Collection<String> nombres) {
        if (nombres.isEmpty()) {
            return;
        }
        List<String> copia = List.copyOf(nombres);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                copia.forEach(AlmacenamientoService.this::eliminar);
            }
        });
    }

    // Evita que un nombre manipulado salga de la carpeta de archivos
    private Path resolver(String nombre) {
        Path ruta = directorio.resolve(nombre).normalize();
        if (!ruta.startsWith(directorio)) {
            throw new IllegalArgumentException("Ruta de archivo inválida");
        }
        return ruta;
    }
}