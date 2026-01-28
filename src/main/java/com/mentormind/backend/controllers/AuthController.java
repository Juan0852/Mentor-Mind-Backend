package com.mentormind.backend.controllers;

import com.mentormind.backend.dtos.auth.LoginUserRequestDTO;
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
        RegisterUserResponseDTO response = authService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ====== LOGIN ======
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody LoginUserRequestDTO request) {
        boolean isAuthenticated = authService.login(request.getEmail(), request.getPassword());

        if (isAuthenticated) {
            return ResponseEntity.ok("Login exitoso");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales inválidas");
        }
    }
}