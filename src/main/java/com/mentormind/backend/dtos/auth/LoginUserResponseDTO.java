package com.mentormind.backend.dtos.auth;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;

/// Respuesta del LOGIN:
/// - token JWT
/// - userSummary: id, username, rol (usuario como referencia)
public class LoginUserResponseDTO {

    private final String token;
    private final UserSummaryResponseDTO user;

    // ====== CONSTRUCTOR COMPLETO (inmutable) ======
    public LoginUserResponseDTO(String token,
                                UserSummaryResponseDTO user) {
        this.token = token;
        this.user = user;
    }

    // ====== GETTERS ======
    public String getToken() {
        return token;
    }

    public UserSummaryResponseDTO getUser() {
        return user;
    }
}
