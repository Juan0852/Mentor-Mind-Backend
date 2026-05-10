package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.userDto.UserMeResponseDTO;
import com.mentormind.backend.dtos.userDto.UserProfileResponseDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.user.UserEntity;

/**
 * USER MAPPER
 * -----------------------------------------------------------------------------
 * Clase responsable de transformar UserEntity en distintos DTOs de respuesta.

 * Responsabilidades:
 * - Entity -> UserMeResponseDTO (perfil propio completo, incluye email)
 * - Entity -> UserProfileResponseDTO (perfil publico, sin email)
 * - Entity -> UserSummaryResponseDTO (referencias / listados)

 * NO:
 * - Accede a base de datos
 * - Contiene lógica de negocio
 * - Maneja seguridad o permisos
 * - Actualiza entidades con datos de request
 */
public final class UserMapper {

    // Constructor privado para evitar instanciación
    private UserMapper() {
    }

    /**
     * Convierte una UserEntity en un UserMeResponseDTO (perfil propio completo).
     * Usado para:
     * - Endpoint GET /me
     * - Respuesta tras actualizar perfil
     */
    public static UserMeResponseDTO toUserMeResponseDto(UserEntity user) {

        if (user == null) {
            return null;
        }

        return new UserMeResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getProfileImageUrl(),
                user.getDescription(),
                user.getPuntuation(),
                user.getRol(),
                user.getMedal(),
                user.getProgrammingLanguages()
        );
    }

    /**
     * Convierte una UserEntity en un UserProfileResponseDTO (perfil publico).
     * Usado para:
     * - Endpoint GET /users/{id}
     *
     * NO incluye el email del usuario porque es informacion sensible.
     */
    public static UserProfileResponseDTO toUserProfileResponseDto(UserEntity user) {

        if (user == null) {
            return null;
        }

        return new UserProfileResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getProfileImageUrl(),
                user.getDescription(),
                user.getPuntuation(),
                user.getRol(),
                user.getMedal(),
                user.getProgrammingLanguages()
        );
    }

    /**
     * Convierte una UserEntity en un UserSummaryResponseDTO (referencia ligera).
     * Usado para:
     * - Autor de posts y comentarios
     * - Listados de amigos
     */
    public static UserSummaryResponseDTO toUserSummaryResponseDto(UserEntity userEntity) {

        if (userEntity == null) {
            return null;
        }

        return new UserSummaryResponseDTO(
                userEntity.getId(),
                userEntity.getUsername(),
                userEntity.getProfileImageUrl(),
                userEntity.getRol()
        );
    }
}
