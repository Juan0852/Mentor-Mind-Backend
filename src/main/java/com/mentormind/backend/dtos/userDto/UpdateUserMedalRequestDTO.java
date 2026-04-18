package com.mentormind.backend.dtos.userDto;

import com.mentormind.backend.entities.enums.Medal;
import jakarta.validation.constraints.NotNull;

public class UpdateUserMedalRequestDTO {

    @NotNull(message = "Medal is required")
    private Medal medal;

    public UpdateUserMedalRequestDTO() {
    }

    public Medal getMedal() {
        return medal;
    }

    public void setMedal(Medal medal) {
        this.medal = medal;
    }
}
