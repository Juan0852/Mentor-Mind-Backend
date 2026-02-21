package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.userDto.UpdateUserRequestDTO;
import com.mentormind.backend.dtos.userDto.UserResponseMeDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.UserEntity;

import java.util.List;

/**
 * USER MAPPER
 * -----------------------------------------------------------------------------
 * Clase responsable de transformar UserEntity en distintos DTOs de respuesta.

 * Responsabilidades:
 * - Entity -> UserResponseDto (perfil completo)
 * - Entity -> UserSummaryResponseDto (referencias / listados)
 * - List<Entity> -> List<SummaryDTO>

 * NO:
 * - Accede a base de datos
 * - Contiene lógica de negocio
 * - Maneja seguridad o permisos
 */
public final class UserMapper {

    // Constructor privado para evitar instanciación
    private UserMapper() {
    }

    /**
     * Convierte una UserEntity en un UserResponseDto (perfil completo).
     * Usado para:
     * - Endpoint /me
     * - Vista completa de perfil
     */
    // Entity a DTO
    public static UserResponseMeDTO toUserResponseMeDto(UserEntity user) {

        if (user == null) {
            return null;
        }

        return new UserResponseMeDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPuntuation(),
                user.getRol(),
                user.getMedal(),
                user.getProgrammingLanguages()
        );
    }

    /**
     * Convierte una UserEntity en un UserSummaryResponseDto.
     * Usado para:
     * - Autor de un post
     * - Listados
     * - Referencias ligeras
     */
    //DTO -> entity
    public static UserSummaryResponseDTO toUserSummaryResponseDto(UserEntity userEntity) {

        if (userEntity == null) {
            return null;
        }

        return new UserSummaryResponseDTO(
                userEntity.getId(),
                userEntity.getUsername(),
                userEntity.getRol()
        );
    }

    /**
     * Convierte una lista de UserEntity en una lista de UserSummaryResponseDto.
     * Nunca se deben exponer entidades directamente.
     */
    public static List<UserSummaryResponseDTO> toUserSummaryList(List<UserEntity> users) {

        if (users == null || users.isEmpty()) {
            return List.of();
        }

        return users.stream()
                .map(UserMapper::toUserSummaryResponseDto)
                .toList();
    }

    // =========================
    // REQUEST DTO -> ENTITY
    // =========================

    /**
     * Map UpdateUserRequestDTO -> UserEntity
     * Solo actualiza campos editables
     */
    public static void updateEntityFromRequest(UserEntity user, UpdateUserRequestDTO request) {
        if (user == null || request == null) return;

        // Solo actualizamos campos permitidos
        user.setUsername(request.getUsername());
    }
}
