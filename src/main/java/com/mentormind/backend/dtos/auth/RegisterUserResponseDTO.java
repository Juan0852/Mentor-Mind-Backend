package com.mentormind.backend.dtos.auth;

import com.mentormind.backend.entities.enums.Rol;
import java.util.List;
import com.mentormind.backend.entities.enums.ProgrammingLanguage;

/**
 * REGISTER RESPONSE
 * -----------------------------------------------------------------------------
 * Datos que devolvemos al frontend justo después de un registro exitoso.
 *
 * Lineamiento:
 * - Es un ResponseDTO, por lo tanto es inmutable.
 * - Se construye con constructor completo.
 * - Expone solo getters.
 * - No tiene constructor vacío ni setters.
 */
public class RegisterUserResponseDTO {

    private final String token;
    private final Long id; // El ID generado por la DB
    private final String username;
    private final String email;
    private final String profileImageUrl;
    private final Rol rol;
    private final List<ProgrammingLanguage> programmingLanguages;

    public RegisterUserResponseDTO(String token,
                                   Long id,
                                   String username,
                                   String email,
                                   String profileImageUrl,
                                   Rol rol,
                                   List<ProgrammingLanguage> programmingLanguages) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
        this.profileImageUrl = profileImageUrl;
        this.rol = rol;
        this.programmingLanguages = programmingLanguages == null
                ? List.of()
                : List.copyOf(programmingLanguages);
    }

    public String getToken() {
        return token;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public Rol getRol() {
        return rol;
    }

    public List<ProgrammingLanguage> getProgrammingLanguages() {
        return programmingLanguages;
    }
}
