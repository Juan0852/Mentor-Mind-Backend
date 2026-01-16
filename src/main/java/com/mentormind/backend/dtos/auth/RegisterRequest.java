package com.mentormind.backend.dtos.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;



public class RegisterRequest {
    /// Username obligatorio
    @NotBlank(message = "El username es obligatorio")
    private String username;

    /// Email obligatorio y con formato válido
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Email inválido")
    private String email;

    /// Contraseña obligatoria con mínimo 8 caracteres
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La longitud de la contraseña debe ser superior a 8 caracteres")
    private String password;
}
