package com.mentormind.backend.exceptions;

/**
 * Excepcion para errores de solicitud del cliente.
 *
 * Se utiliza cuando los datos recibidos son invalidos, incompletos o no cumplen
 * una regla basica del dominio. El GlobalExceptionHandler la traduce a HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
