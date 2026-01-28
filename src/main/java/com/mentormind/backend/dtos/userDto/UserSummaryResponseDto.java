package com.mentormind.backend.dtos.userDto;

import com.mentormind.backend.entities.enums.Rol;

/// Para listados o referencias ligeras (como autor de un post) (LISTADOS)
public class UserSummaryResponseDto {

    private final Long id;
    private final String username;
    private final Rol rol;

    // ====== CONSTRUCTOR ======
    public UserSummaryResponseDto(Long id, String username, Rol rol) {
        this.id = id;
        this.username = username;
        this.rol = rol;
    }

    // === GETTERS ===
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Rol getRol() {
        return rol;
    }
}

