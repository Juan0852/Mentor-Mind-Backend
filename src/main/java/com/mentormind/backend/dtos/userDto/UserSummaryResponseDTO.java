package com.mentormind.backend.dtos.userDto;

import com.mentormind.backend.entities.enums.Rol;

/**
 * USER SUMMARY RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa una versión reducida de un usuario.
 *
 * Se utiliza en:
 * - Referencias (autor de un post, comentarios, listados)
 *
 * Contiene únicamente datos identificativos básicos.
 *
 * Es inmutable.
 *
 * Responsabilidad:
 * - Representar un usuario de forma ligera en otros recursos.
 */
public class UserSummaryResponseDTO {

    private final Long id;
    private final String username;
    private final String profileImageUrl;
    private final Rol rol;

    // ====== CONSTRUCTOR ======
    public UserSummaryResponseDTO(Long id, String username, String profileImageUrl, Rol rol) {
        this.id = id;
        this.username = username;
        this.profileImageUrl = profileImageUrl;
        this.rol = rol;
    }

    // === GETTERS ===
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public Rol getRol() {
        return rol;
    }
}
