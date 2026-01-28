package com.mentormind.backend.dtos.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * LOGIN REQUEST
 * -----------------------------------------------------------------------------
 * Representa los datos necesarios para autenticarse.

 * Se pide:
 * - email → identificador del usuario
 * - password → contraseña en texto plano

 * NO se pide:
 * - id
 * - rol
 * - state
 * - puntuation
 * - nada interno del sistema
 */
public class LoginUserRequestDTO {

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    // Constructor vacío (JPA no lo necesita, Spring sí)
    public LoginUserRequestDTO() {
    }

    // Getters y setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Nunca devolver password en responses
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
