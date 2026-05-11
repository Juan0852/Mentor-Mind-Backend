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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final MedalService medalService;

    public UserController(UserService userService, MedalService medalService) {
        this.userService = userService;
        this.medalService = medalService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserMeResponseDTO> getMe(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                userService.getMe(userDetails.getId())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponseDTO> getUserProfile(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                userService.getUserProfile(id, userDetails.getId())
        );
    }

    @PatchMapping("/me")
    public ResponseEntity<UserMeResponseDTO> updateMe(
            @Valid @RequestBody UpdateUserRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                userService.updateUser(userDetails.getId(), request)
        );
    }

    @PatchMapping("/me/deactivate")
    public ResponseEntity<ApiMessageResponseDTO> deactivateMe(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        userService.softDeleteUser(userDetails.getId());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Usuario desactivado correctamente")
        );
    }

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