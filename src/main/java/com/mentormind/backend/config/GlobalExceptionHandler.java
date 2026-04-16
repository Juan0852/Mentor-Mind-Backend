package com.mentormind.backend.config;

import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import com.mentormind.backend.exceptions.InvalidCredentialExceptions;
import com.mentormind.backend.exceptions.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidCredentialExceptions.class)
    public ResponseEntity<ApiMessageResponseDTO> handleInvalidCredentials(
            InvalidCredentialExceptions ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED) // ← AQUÍ defines 401
                .body(new ApiMessageResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiMessageResponseDTO> handleNotFound(
            NotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND) // ← AQUÍ defines 404
                .body(new ApiMessageResponseDTO(ex.getMessage()));
    }
}