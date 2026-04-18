package com.mentormind.backend.dtos.userDto;

import jakarta.validation.constraints.NotNull;

public class UpdateUserPuntuationRequestDTO {

    @NotNull(message = "Puntuation is required")
    private Integer puntuation;

    public UpdateUserPuntuationRequestDTO() {
    }

    public Integer getPuntuation() {
        return puntuation;
    }

    public void setPuntuation(Integer puntuation) {
        this.puntuation = puntuation;
    }
}
