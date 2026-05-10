package com.mentormind.backend.dtos.userDto;

import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.enums.ProgrammingLanguage;
import com.mentormind.backend.entities.enums.Rol;

import java.util.List;

/**
 * USER PROFILE RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa la informacion publica del perfil de un usuario.
 *
 * Se utiliza en:
 * - Endpoint GET /users/{id}
 *
 * A diferencia de UserMeResponseDTO, NO incluye el email porque
 * es informacion sensible que solo ve el propio usuario.
 *
 * Es inmutable.
 *
 * Responsabilidad:
 * - Exponer datos publicos del perfil de otro usuario.
 */
public class UserProfileResponseDTO {

    private final Long id;
    private final String username;
    private final String profileImageUrl;
    private final String description;
    private final Integer puntuation;
    private final Rol rol;
    private final Medal medal;
    private final Integer nextRankPoints;
    private final Double progressToNextRank;
    private final List<ProgrammingLanguage> programmingLanguages;

    public UserProfileResponseDTO(Long id,
                                   String username,
                                   String profileImageUrl,
                                   String description,
                                   Integer puntuation,
                                   Rol rol,
                                   Medal medal,
                                   Integer nextRankPoints,
                                   Double progressToNextRank,
                                   List<ProgrammingLanguage> programmingLanguages) {
        this.id = id;
        this.username = username;
        this.profileImageUrl = profileImageUrl;
        this.description = description;
        this.puntuation = puntuation;
        this.rol = rol;
        this.medal = medal;
        this.nextRankPoints = nextRankPoints;
        this.progressToNextRank = progressToNextRank;
        this.programmingLanguages = programmingLanguages == null
                ? List.of()
                : List.copyOf(programmingLanguages);
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public String getDescription() {
        return description;
    }

    public Integer getPuntuation() {
        return puntuation;
    }

    public Rol getRol() {
        return rol;
    }

    public Medal getMedal() {
        return medal;
    }

    public Integer getNextRankPoints() {
        return nextRankPoints;
    }

    public Double getProgressToNextRank() {
        return progressToNextRank;
    }

    public List<ProgrammingLanguage> getProgrammingLanguages() {
        return programmingLanguages;
    }
}