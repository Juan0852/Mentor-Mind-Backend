package com.mentormind.backend.dtos.userDto;

/**
 * UPDATE USER REQUEST DTO
 * -----------------------------------------------------------------------------
 * Representa los datos editables del perfil de usuario.
 *
 * Se utiliza en:
 * - Endpoint PUT /users/{id}
 *
 * Contiene únicamente los campos que el usuario puede modificar.
 *
 * No incluye campos sensibles como rol o estado.
 *
 * Responsabilidad:
 * - Transportar datos de actualización hacia la capa Service.
 */
public class UpdateUserRequestDTO {

    private String username;

    private String profileImageUrl;

    private String description;

    // ====== CONSTRUCTOR VACIO ======
    public UpdateUserRequestDTO() {
    }

    // ====== GETTERS AND SETTERS  ======
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
