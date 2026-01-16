package com.mentormind.backend.controllers;

import com.mentormind.backend.services.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private IUserService userService;

    /// Obtener solo los usuarios activados
    @GetMapping
    public ResponseEntity<List<UserDTO>> getUserEntity(){
        return ResponseEntity.ok(userService.mostrarUsuariosActivos());
    }

    /// Crear usuario
    @PostMapping
    public ResponseEntity<UserDTO> crearUsuario(@RequestBody UserDTO userDTO){
        return ResponseEntity.ok(userService.crearUsuario(userDTO));
    }

    /// Actualizar usuario
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> actualizarUsuario(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(userService.actualizarUsuario(id, userDTO));
    }

    /// Eliminar usuario (softdelete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        userService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

}
