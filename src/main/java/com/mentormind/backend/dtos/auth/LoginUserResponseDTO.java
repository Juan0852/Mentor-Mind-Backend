package com.mentormind.backend.dtos.auth;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;

/// Respuesta del LOGIN:
/// - token JWT
/// - mensaje (opcional)
/// - userSummary: id, username, rol (usuario como referencia)
public class LoginUserResponseDTO {

    private final String token;
    private final String message;
    private final UserSummaryResponseDTO user;

    // ====== CONSTRUCTOR COMPLETO (inmutable) ======
    public LoginUserResponseDTO(String token,
                                String message,
                                UserSummaryResponseDTO user) {
        this.token = token;
        this.message = message;
        this.user = user;
    }

    // ====== GETTERS ======
    public String getToken() {
        return token;
    }

    public String getMessage() {
        return message;
    }

    public UserSummaryResponseDTO getUser() {
        return user;
    }
}
