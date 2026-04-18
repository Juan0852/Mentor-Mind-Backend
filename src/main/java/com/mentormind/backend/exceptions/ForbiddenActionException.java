package com.mentormind.backend.exceptions;

/**
 * Excepcion para acciones no permitidas al usuario autenticado.
 *
 * Se utiliza cuando el usuario existe y esta autenticado, pero no puede realizar
 * una accion concreta sobre un recurso. El GlobalExceptionHandler la traduce a
 * HTTP 403.
 */
public class ForbiddenActionException extends RuntimeException {

    public ForbiddenActionException(String message) {
        super(message);
    }
}
