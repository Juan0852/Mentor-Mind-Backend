package com.mentormind.backend.controllers;


import com.mentormind.backend.config.CustomUserDetails;
import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import com.mentormind.backend.dtos.userDto.UpdateUserRequestDTO;
import com.mentormind.backend.dtos.userDto.UserMeResponseDTO;
import com.mentormind.backend.dtos.userDto.UserProfileResponseDTO;
import com.mentormind.backend.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/users")
public class UserController { // Nombre corregido a UserController

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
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
}
