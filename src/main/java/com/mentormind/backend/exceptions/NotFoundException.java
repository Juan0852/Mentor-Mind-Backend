package com.mentormind.backend.exceptions;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {

        super(message);
    }

    // Constructor con mensaje y causa
    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor con formato de mensaje
    public NotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s no encontrado con %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
