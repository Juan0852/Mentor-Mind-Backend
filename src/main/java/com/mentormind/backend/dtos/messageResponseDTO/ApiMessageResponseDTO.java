package com.mentormind.backend.dtos.messageResponseDTO;

/**
 * API MESSAGE RESPONSE DTO
 * -----------------------------------------------------------------------------
 * DTO simple para respuestas donde la API solo necesita comunicar el resultado
 * de una accion y no tiene una entidad o recurso que devolver.
 *
 * Uso recomendado:
 * - Confirmaciones de operaciones sin body de dominio.
 * - Activar/desactivar recursos.
 * - Soft delete.
 * - Respuestas simples de error/autorizacion.
 *
 * Lineamiento:
 * - Es un ResponseDTO, por lo tanto es inmutable.
 * - Se construye con constructor completo.
 * - Expone solo getters.
 *
 * No debe usarse para envolver respuestas que ya devuelven una entidad o DTO
 * especifico, como LoginUserResponseDTO, RegisterUserResponseDTO,
 * PostResponseDTO o UserMeResponseDTO.
 */
public class ApiMessageResponseDTO {

    private final String message;

    public ApiMessageResponseDTO(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
