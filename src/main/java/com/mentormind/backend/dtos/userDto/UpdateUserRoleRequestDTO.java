package com.mentormind.backend.dtos.userDto;

import com.mentormind.backend.entities.enums.Rol;
import jakarta.validation.constraints.NotNull;

public class UpdateUserRoleRequestDTO {

    @NotNull(message = "Role is required")
    private Rol rol;

    public UpdateUserRoleRequestDTO() {
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
