package com.mentormind.backend.exceptions;

/**
 * Excepcion para conflictos por recursos duplicados.
 *
 * Se utiliza cuando el cliente intenta crear o actualizar un recurso con un
 * valor que ya existe, por ejemplo un username ocupado. El GlobalExceptionHandler
 * la traduce a HTTP 409.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
