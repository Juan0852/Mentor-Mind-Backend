package com.mentormind.backend.dtos.userDto;

import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.enums.ProgrammingLanguage;
import com.mentormind.backend.entities.enums.Rol;

import java.util.List;

/**
 * USER RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Respuesta completa para cuando se solicitan los datos de un usuario (PERFIL PROPIO).
 * Se utiliza para:
 * - Ver el perfil de un usuario
 * - Endpoint /me
 * - Detalle completo de usuario
 */
public class UserResponseMeDto {

    private final Long id;
    private final String username;
    private final String email;
    private final Integer puntuation;
    private final Rol rol;
    private final Medal medal;
    private final List<ProgrammingLanguage> programmingLanguages;

    // ====== CONSTRUCTOR ======
    public UserResponseMeDto(Long id,
                             String username,
                             String email,
                             Integer puntuation,
                             Rol rol,
                             Medal medal,
                             List<ProgrammingLanguage> programmingLanguages) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.puntuation = puntuation;
        this.rol = rol;
        this.medal = medal;
        this.programmingLanguages = programmingLanguages;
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


    public Integer getPuntuation() {
        return puntuation;
    }


    public Rol getRol() {
        return rol;
    }


    public Medal getMedal() {
        return medal;
    }


    public List<ProgrammingLanguage> getProgrammingLanguages() {
        return programmingLanguages;
    }


}
