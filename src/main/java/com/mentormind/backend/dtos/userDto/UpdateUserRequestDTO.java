package com.mentormind.backend.dtos.userDto;

import jakarta.validation.constraints.NotBlank;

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

    @NotBlank(message = "El username no puede estar vacio")
    private String username;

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
}
