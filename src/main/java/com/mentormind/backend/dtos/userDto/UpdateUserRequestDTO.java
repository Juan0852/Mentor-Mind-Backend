package com.mentormind.backend.dtos.userDto;

/// Para actualizar datos básicos del perfil de usuario
public class UpdateUserRequestDTO {

    private final String username;

    // ==== CONSTRUCTOR ====
    public UpdateUserRequestDTO(String username) {
        this.username = username;
    }

    // ==== GETTERS ====
    public String getUsername() {
        return username;
    }
}
