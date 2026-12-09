package com.proyecto.proyectojunior.exception;

/**
 * Excepción personalizada para indicar que una solicitud es inválida.
 */
public class SolicitudInvalidaException extends RuntimeException {

    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}