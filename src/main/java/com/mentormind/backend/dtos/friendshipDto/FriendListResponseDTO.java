package com.mentormind.backend.dtos.friendshipDto;

import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.enums.Rol;

/**
 * FRIEND LIST RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa la informacion publica de un amigo en una lista de amigos.
 *
 * Se utiliza en:
 * - GET /friendships/me/friends
 * - GET /friendships/users/{id}/friends
 * - GET /friendships/mutual/{id}
 *
 * Es inmutable.
 *
 * Responsabilidad:
 * - Exponer datos publicos del amigo sin informacion sensible como el email.
 */
public class FriendListResponseDTO {

    private final Long id;
    private final String username;
    private final String profileImageUrl;
    private final Medal medal;
    private final Rol rol;

    public FriendListResponseDTO(Long id,
                                  String username,
                                  String profileImageUrl,
                                  Medal medal,
                                  Rol rol) {
        this.id = id;
        this.username = username;
        this.profileImageUrl = profileImageUrl;
        this.medal = medal;
        this.rol = rol;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public Medal getMedal() {
        return medal;
    }

    public Rol getRol() {
        return rol;
    }
}