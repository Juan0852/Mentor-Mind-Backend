package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.auth.LoginUserResponseDTO;
import com.mentormind.backend.dtos.auth.RegisterUserRequestDTO;
import com.mentormind.backend.dtos.auth.RegisterUserResponseDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.user.UserEntity;

import java.util.List;

public final class AuthMapper {

    // Constructor privado para evitar instanciación
    private AuthMapper() {}

    // ====== REQUEST DTO -> ENTITY ======
    public static UserEntity toEntity(RegisterUserRequestDTO dto, String passwordHash) {
        if (dto == null) return null;

        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword_hash(passwordHash);
        user.setProfileImageUrl(dto.getProfileImageUrl());
        user.setRol(dto.getRol());
        user.setProgrammingLanguages(
                dto.getProgrammingLanguages() == null
                        ? List.of()
                        : dto.getProgrammingLanguages()
        );

        return user;
    }


    // ====== ENTITY -> RESPONSE DTO ======
    public static RegisterUserResponseDTO toResponseDTO(UserEntity entity, String token) {
        if (entity == null) return null;

        return new RegisterUserResponseDTO(
                token,
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getProfileImageUrl(),
                entity.getRol(),
                entity.getProgrammingLanguages()
        );
    }

    public static LoginUserResponseDTO toLoginResponseDTO(UserEntity entity, String token) {
        if (entity == null) return null;

        UserSummaryResponseDTO userSummary = UserMapper.toUserSummaryResponseDto(entity);

        return new LoginUserResponseDTO(
                token,
                userSummary
        );
    }
}
