package com.mentormind.backend.dtos.auth;

import com.mentormind.backend.entities.enums.Rol;
import java.util.List;
import com.mentormind.backend.entities.enums.ProgrammingLanguage;

/**
 * REGISTER RESPONSE
 * -----------------------------------------------------------------------------
 * Datos que devolvemos al frontend justo después de un registro exitoso.
 */
public class RegisterUserResponseDTO {

    private final String token;
    private final Long id; // El ID generado por la DB
    private final String username;
    private final String email;
    private final Rol rol;
    private final List<ProgrammingLanguage> programmingLanguages;
    private final String message; // Ej: "Usuario registrado exitosamente"

    public RegisterUserResponseDTO(String token, Long id, String username, String email, Rol rol, List<ProgrammingLanguage> programmingLanguages, String message) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
        this.rol = rol;
        this.programmingLanguages = programmingLanguages;
        this.message = message;
    }

    // Getters

    public String getToken() {return token;}
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Rol getRol() { return rol; }
    public List<ProgrammingLanguage> getProgrammingLanguages() { return programmingLanguages; }
    public String getMessage() { return message; }
}