package com.mentormind.backend.controllers;

import com.mentormind.backend.dtos.healthDto.HealthResponseDTO;
import com.mentormind.backend.dtos.healthDto.ModuleHealthResponseDTO;
import com.mentormind.backend.entities.enums.HealthModule;
import com.mentormind.backend.services.HealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
public class HealthController {

    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping
    public ResponseEntity<HealthResponseDTO> getHealth() {
        return ResponseEntity.ok(healthService.getHealth());
    }

    @GetMapping("/{module}")
    public ResponseEntity<ModuleHealthResponseDTO> getModuleHealth(
            @PathVariable HealthModule module) {

        return ResponseEntity.ok(healthService.getModuleHealth(module));
    }
}
