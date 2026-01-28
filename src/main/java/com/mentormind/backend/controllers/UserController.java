package com.mentormind.backend.controllers;
/*
import com.mentormind.backend.dtos.auth.RegisterUserRequestDTO;
import com.mentormind.backend.dtos.auth.RegisterUserResponseDTO;
import com.mentormind.backend.dtos.postDto.PostSummaryResponseDto;
import com.mentormind.backend.dtos.userDto.UpdateUserRequestDTO;
import com.mentormind.backend.dtos.userDto.UserResponseDto;
import com.mentormind.backend.services.auth.AuthService;
import com.mentormind.backend.services.IUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController { // Nombre corregido a UserController

    private final IUserService userService;
    private final AuthService authService;

    // Inyección de ambos servicios en el constructor
    public UserController(IUserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    // ====== LISTAR USUARIOS ACTIVOS ======
    @GetMapping
    public ResponseEntity<List<PostSummaryResponseDto>> getUsuariosActivos() {
        List<PostSummaryResponseDto> usuarios = userService.mostrarUsuariosActivos();
        return ResponseEntity.ok(usuarios);
    }

    // ====== CREAR USUARIO (Usa AuthService) ======
    @PostMapping
    public ResponseEntity<RegisterUserResponseDTO> crearUsuario(
            @Valid @RequestBody RegisterUserRequestDTO request) {

        // Delegamos la lógica de encriptación y guardado al AuthService
        authService.register(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getRol(),
                request.getProgrammingLanguages()
        );

        // Construimos el Response DTO
        RegisterUserResponseDTO response = new RegisterUserResponseDTO();
        response.setUsername(request.getUsername());
        response.setEmail(request.getEmail());
        response.setRol(request.getRol());
        response.setProgrammingLanguages(request.getProgrammingLanguages());
        response.setMessage("Usuario creado exitosamente");

        return ResponseEntity.status(201).body(response);
    }

    // ====== ACTUALIZAR USUARIO (Usa IUserService) ======
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequestDTO request) {

        // Aquí asumo que tu Service devuelve UserResponseDto como lo tenías antes
        UserResponseDto updatedUser = userService.actualizarUsuario(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    // ====== ELIMINAR USUARIO (Usa IUserService) ======
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        userService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
*/
