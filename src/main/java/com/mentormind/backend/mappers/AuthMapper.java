package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.auth.RegisterUserRequestDTO;
import com.mentormind.backend.dtos.auth.RegisterUserResponseDTO;
import com.mentormind.backend.entities.UserEntity;
import com.mentormind.backend.entities.enums.State;

public final class AuthMapper {

    // Constructor privado para evitar instanciación
    private AuthMapper() {}

    // ====== ESTO ES LO QUE TE FALTA: DTO -> ENTITY ======
    public static UserEntity toEntity(RegisterUserRequestDTO dto, String passwordHash) {
        if (dto == null) return null;

        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword_hash(passwordHash);
        user.setRol(dto.getRol());
        user.setProgrammingLanguages(dto.getProgrammingLanguages());

        return user;
    }


    // ====== ENTITY -> RESPONSE DTO ======
    public static RegisterUserResponseDTO toResponseDTO(UserEntity entity,String token, String message) {
        if (entity == null) return null;

        return new RegisterUserResponseDTO(
                token,
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getRol(),
                entity.getProgrammingLanguages(),
                message
        );
    }
}