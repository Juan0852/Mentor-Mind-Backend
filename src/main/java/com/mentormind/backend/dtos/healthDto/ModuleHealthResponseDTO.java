package com.mentormind.backend.dtos.healthDto;

import com.mentormind.backend.entities.enums.HealthModule;
import com.mentormind.backend.entities.enums.HealthStatus;

import java.time.LocalDateTime;

/**
 * MODULE HEALTH RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa el estado de salud de un modulo concreto del backend.
 *
 * Lineamiento:
 * - Es un ResponseDTO, por lo tanto es inmutable.
 * - Se construye con constructor completo.
 * - Expone solo getters.
 * - No tiene constructor vacio ni setters.
 */
public class ModuleHealthResponseDTO {

    private final HealthModule module;
    private final HealthStatus status;
    private final String message;
    private final LocalDateTime checkedAt;

    public ModuleHealthResponseDTO(HealthModule module,
                                   HealthStatus status,
                                   String message,
                                   LocalDateTime checkedAt) {
        this.module = module;
        this.status = status;
        this.message = message;
        this.checkedAt = checkedAt;
    }

    public HealthModule getModule() {
        return module;
    }

    public HealthStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }
}
