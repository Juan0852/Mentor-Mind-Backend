package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.userDto.UserMeResponseDTO;
import com.mentormind.backend.dtos.userDto.UserProfileResponseDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.user.UserEntity;

/**
 * USER MAPPER
 * -----------------------------------------------------------------------------
 * Clase responsable de transformar UserEntity en distintos DTOs de respuesta.

 * Responsabilidades:
 * - Entity + progress data -> UserMeResponseDTO (perfil propio completo, incluye email)
 * - Entity + progress data -> UserProfileResponseDTO (perfil publico, sin email)
 * - Entity -> UserSummaryResponseDTO (referencias / listados)

 * NOTA:
 * - nextRankPoints y progressToNextRank se calculan en UserProgressService
 *   y se pasan como parametros porque este mapper es estatico y no tiene
 *   acceso a servicios.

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

    public static UserMeResponseDTO toUserMeResponseDto(UserEntity user,
                                                          Integer nextRankPoints,
                                                          Double progressToNextRank) {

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
                nextRankPoints,
                progressToNextRank,
                user.getProgrammingLanguages()
        );
    }

public static UserProfileResponseDTO toUserProfileResponseDto(UserEntity user,
                                                                     Integer nextRankPoints,
                                                                     Double progressToNextRank,
                                                                     Long postsCount,
                                                                     Long starsReceived,
                                                                     Long coursesPublished,
                                                                     Long questionsCount,
                                                                     Long projectsCount,
                                                                     Long friendsCount,
                                                                     Long mutualFriendsCount) {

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
                nextRankPoints,
                progressToNextRank,
                user.getProgrammingLanguages(),
                postsCount,
                starsReceived,
                coursesPublished,
                questionsCount,
                projectsCount,
                friendsCount,
                mutualFriendsCount
        );
    }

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
