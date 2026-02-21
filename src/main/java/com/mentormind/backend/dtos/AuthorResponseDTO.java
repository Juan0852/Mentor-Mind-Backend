package com.mentormind.backend.dtos;

import com.mentormind.backend.entities.enums.Rol;

/**
 * AUTHOR RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa la información básica de un autor dentro de un recurso
 * (por ejemplo, el autor de un post).
 *
 * Es una representación ligera del usuario asociada al rol de autor.
 *
 * Es inmutable.
 *
 * Responsabilidad:
 * - Exponer datos identificativos del autor en otros recursos.
 */
public class AuthorResponseDTO {

    private final Long id;
    private final String username;
    private final Rol rol;

    // ====== CONSTRUCTOR  ======
    public AuthorResponseDTO(Long id, String username, Rol rol) {
        this.id = id;
        this.username = username;
        this.rol = rol;
    }

    // ====== GETTERS ======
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
