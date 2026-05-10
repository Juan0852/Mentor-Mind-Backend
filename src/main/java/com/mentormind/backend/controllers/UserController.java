package com.mentormind.backend.controllers;


import com.mentormind.backend.config.CustomUserDetails;
import com.mentormind.backend.dtos.medalDto.MedalProgressResponseDTO;
import com.mentormind.backend.dtos.medalDto.UserMedalResponseDTO;
import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import com.mentormind.backend.dtos.userDto.UpdateUserRequestDTO;
import com.mentormind.backend.dtos.userDto.UserMeResponseDTO;
import com.mentormind.backend.dtos.userDto.UserProfileResponseDTO;
import com.mentormind.backend.services.MedalService;
import com.mentormind.backend.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/users")
public class UserController { // Nombre corregido a UserController

    private final UserService userService;
    private final MedalService medalService;

    public UserController(UserService userService, MedalService medalService) {
        this.userService = userService;
        this.medalService = medalService;
    }

    // ====== CONSULTAR PERFIL PROPIO ======
    @GetMapping("/me")
    public ResponseEntity<UserMeResponseDTO> getMe(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                userService.getMe(userDetails.getId())
        );
    }

    // ====== CONSULTAR PERFIL PUBLICO DE OTRO PERSONA ======
    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponseDTO> getUserProfile(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserProfile(id));
    }

    // ====== ACTUALIZAR PERFIL PROPIO ======
    @PatchMapping("/me")
    public ResponseEntity<UserMeResponseDTO> updateMe(
            @Valid @RequestBody UpdateUserRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                userService.updateUser(userDetails.getId(), request)
        );
    }

    // ====== DESACTIVAR CUENTA PROPIA ======
    @PatchMapping("/me/deactivate")
    public ResponseEntity<ApiMessageResponseDTO> deactivateMe(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        userService.softDeleteUser(userDetails.getId());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Usuario desactivado correctamente")
        );
    }

    // ====== MEDALLAS ======
    @GetMapping("/me/medals")
    public ResponseEntity<List<UserMedalResponseDTO>> getMyMedals(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(medalService.getMyMedals(userDetails.getId()));
    }

    @GetMapping("/me/medals/progress")
    public ResponseEntity<MedalProgressResponseDTO> getMedalProgress(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(medalService.getMedalProgress(userDetails.getId()));
    }
}
