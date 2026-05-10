package com.mentormind.backend.dtos.userDto;

import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.enums.ProgrammingLanguage;
import com.mentormind.backend.entities.enums.Rol;

import java.util.List;

/**
 * USER ME RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa la información completa del usuario autenticado.
 *
 * Se utiliza en:
 * - Endpoint GET /users/me
 *
 * Contiene datos detallados del perfil propio.
 *
 * Lineamiento:
 * - Es un ResponseDTO, por lo tanto es inmutable.
 * - Se construye con constructor completo.
 * - Expone solo getters.
 * - No tiene constructor vacio ni setters.
 *
 * No contiene lógica de negocio.
 *
 * Responsabilidad:
 * - Exponer el estado actual del usuario autenticado.
 */
public class UserMeResponseDTO {

private final Long id;
    private final String username;
    private final String email;
    private final String profileImageUrl;
    private final String description;
    private final Integer puntuation;
    private final Rol rol;
    private final Medal medal;
    private final Integer nextRankPoints;
    private final Double progressToNextRank;
    private final List<ProgrammingLanguage> programmingLanguages;

    // ====== CONSTRUCTOR ======
    public UserMeResponseDTO(Long id,
                              String username,
                              String email,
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
        this.email = email;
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

    // ====== GETTERS  ======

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
