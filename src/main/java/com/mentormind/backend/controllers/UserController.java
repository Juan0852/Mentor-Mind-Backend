package com.mentormind.backend.controllers;


import com.mentormind.backend.services.UserService;
import com.mentormind.backend.services.auth.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/users")
public class UserController { // Nombre corregido a UserController

    private final UserService userService;
    private final AuthService authService;

    // Inyección de ambos servicios en el constructor
    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }


    // ====== ELIMINAR USUARIO  ======
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {

        userService.softDeleteUser(id);

        return ResponseEntity.noContent().build();
    }
}

