package com.mentormind.backend.dtos.healthDto;

import com.mentormind.backend.entities.enums.HealthStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * HEALTH RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa el estado general del backend y el detalle por modulo.
 *
 * Lineamiento:
 * - Es un ResponseDTO, por lo tanto es inmutable.
 * - Se construye con constructor completo.
 * - Expone solo getters.
 * - No tiene constructor vacio ni setters.
 */
public class HealthResponseDTO {

    private final HealthStatus status;
    private final LocalDateTime checkedAt;
    private final List<ModuleHealthResponseDTO> modules;

    public HealthResponseDTO(HealthStatus status,
                             LocalDateTime checkedAt,
                             List<ModuleHealthResponseDTO> modules) {
        this.status = status;
        this.checkedAt = checkedAt;
        this.modules = List.copyOf(modules);
    }

    public HealthStatus getStatus() {
        return status;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public List<ModuleHealthResponseDTO> getModules() {
        return modules;
    }
}
