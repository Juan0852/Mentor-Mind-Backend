package com.mentormind.backend.controllers;

import com.mentormind.backend.dtos.auth.LoginUserRequestDTO;
import com.mentormind.backend.dtos.auth.LoginUserResponseDTO;
import com.mentormind.backend.dtos.auth.RegisterUserRequestDTO;
import com.mentormind.backend.dtos.auth.RegisterUserResponseDTO;
import com.mentormind.backend.services.auth.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ====== REGISTRO ======
    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponseDTO> register(@Valid @RequestBody RegisterUserRequestDTO request) {
        // El controlador solo recibe, el Service ejecuta la lógica y devuelve el DTO listo
        RegisterUserResponseDTO response = authService.registerAndLogin(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ====== LOGIN ======
    @PostMapping("/login")
    public ResponseEntity<LoginUserResponseDTO> login(
            @Valid @RequestBody LoginUserRequestDTO request) {

        LoginUserResponseDTO response = authService.login(request);
        return ResponseEntity.ok(response);
    }

}