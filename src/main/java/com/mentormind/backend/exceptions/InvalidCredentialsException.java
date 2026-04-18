package com.mentormind.backend.exceptions;

/**
 * Excepcion para fallos de autenticacion.
 *
 * Se utiliza cuando el email, password o estado del usuario no permiten iniciar
 * sesion. El mensaje debe ser generico para no revelar si existe una cuenta. El
 * GlobalExceptionHandler la traduce a HTTP 401.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
