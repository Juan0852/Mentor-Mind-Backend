package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.userDto.UserMeResponseDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.user.UserEntity;

/**
 * USER MAPPER
 * -----------------------------------------------------------------------------
 * Clase responsable de transformar UserEntity en distintos DTOs de respuesta.

 * Responsabilidades:
 * - Entity -> UserMeResponseDTO (perfil completo)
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
     * Convierte una UserEntity en un UserMeResponseDTO (perfil completo).
     * Usado para:
     * - Endpoint /me
     * - Vista completa de perfil
     */
    // Entity a DTO
    public static UserMeResponseDTO toUserMeResponseDto(UserEntity user) {

        if (user == null) {
            return null;
        }

        return new UserMeResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getProfileImageUrl(),
                user.getPuntuation(),
                user.getRol(),
                user.getMedal(),
                user.getProgrammingLanguages()
        );
    }

    // Entity -> DTO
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
