package com.mentormind.backend.dtos.auth;



public class AuthResponse {
    /// Token JWT que el frontend guardará para autenticarse en futuras peticiones
    private String token;

    /// Username del usuario autenticado
    private String username;

    /// Email del usuario autenticado
    private String email;
}
