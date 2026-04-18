package com.mentormind.backend.dtos.auth;

import com.mentormind.backend.entities.enums.ProgrammingLanguage;
import com.mentormind.backend.entities.enums.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * REGISTER REQUEST
 * -----------------------------------------------------------------------------
 * Representa los datos que el cliente DEBE enviar para registrarse en el sistema.

 * Lógica de entrada:
 * - Solo se piden datos que el usuario puede y debe decidir.
 * - No se permiten campos que el sistema controla internamente.

 * Se pide:
 * - username → nombre visible del usuario
 * - email → identificador único para login
 * - password → contraseña en texto plano (se encripta en el Service)
 * - profileImageUrl → URL de imagen de perfil
 * - rol → tipo de usuario (STUDENT / TEACHER)
 * - programmingLanguages → tecnologías que domina el usuario

 * NO se pide:
 * - id → lo genera la base de datos
 * - puntuation → se inicializa en 0 por el sistema
 * - medal → se asigna según lógica interna
 * - state → controlado por el backend
 * - deletedAt → soft delete interno
 */
public class RegisterUserRequestDTO {

    @NotBlank(message = "Username is required")
    private String username;

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must have at least 6 characters")
    private String password;

    private String profileImageUrl;

    @NotNull(message = "Role is required")
    private Rol rol;

    /// TODO Crear excepcion personalizada por si no coloca lenguajes de progrmaacion
    private List<ProgrammingLanguage> programmingLanguages;

    // ====== CONSTRUCTOR VACÍO ======
    public RegisterUserRequestDTO() {
    }

    // ====== GETTERS Y SETTERS ======

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }
    // Nunca exponer el password fuera del backend
    public void setPassword(String password) {
        this.password = password;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public Rol getRol() {
        return rol;
    }
    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public List<ProgrammingLanguage> getProgrammingLanguages() {
        return programmingLanguages;
    }
    public void setProgrammingLanguages(List<ProgrammingLanguage> programmingLanguages) {
        this.programmingLanguages = programmingLanguages;
    }
}
