package com.mentormind.backend.controllers;

import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import com.mentormind.backend.dtos.userDto.UpdateUserMedalRequestDTO;
import com.mentormind.backend.dtos.userDto.UpdateUserPuntuationRequestDTO;
import com.mentormind.backend.dtos.userDto.UpdateUserRoleRequestDTO;
import com.mentormind.backend.services.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/admin")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiMessageResponseDTO> activateUser(@PathVariable Long id) {

        adminUserService.activateUser(id);

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Usuario activado correctamente")
        );
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiMessageResponseDTO> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequestDTO request) {

        adminUserService.updateUserRole(id, request.getRol());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Rol de usuario actualizado correctamente")
        );
    }

    @PatchMapping("/{id}/medal")
    public ResponseEntity<ApiMessageResponseDTO> updateUserMedal(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserMedalRequestDTO request) {

        adminUserService.updateUserMedal(id, request.getMedal());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Medalla de usuario actualizada correctamente")
        );
    }

    @PatchMapping("/{id}/puntuation")
    public ResponseEntity<ApiMessageResponseDTO> updateUserPuntuation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserPuntuationRequestDTO request) {

        adminUserService.updateUserPuntuation(id, request.getPuntuation());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Puntuacion de usuario actualizada correctamente")
        );
    }
}
