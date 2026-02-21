package com.mentormind.backend.services;

import com.mentormind.backend.dtos.userDto.UpdateUserRequestDTO;
import com.mentormind.backend.entities.PostEntity;
import com.mentormind.backend.entities.UserEntity;
import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.enums.Rol;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.repositories.PostRepository;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * USER SERVICE
 * -----------------------------------------------------------------------------
 * Responsabilidad:
 * - Gestión del usuario ya existente / autenticado.
 *
 * Qué SÍ hace:
 * - Soft delete de usuarios
 * - Activar / desactivar cuentas
 * - Edición de perfil (username, lenguajes, etc.)
 * - Gestión de roles (STUDENT, TEACHER, etc.)
 * - Gestión de puntuación y medallas
 *
 * Qué NO hace:
 * - Login
 * - Registro
 * - Encriptación de contraseñas
 * - Validación de credenciales
 *
 * Notas:
 * - No usa PasswordEncoder
 * - No conoce detalles de autenticación
 * - Trabaja con usuarios ya creados
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    // ====== CONSTRUCTOR ======
    public UserService(UserRepository userRepository, PostRepository postRepository) {
        this.userRepository = userRepository;
    }

    // ====== SOFT DELETE ======
    @Transactional
    public void softDeleteUser(Long userId) {

        // Buscar solo usuarios ACTIVATED
        UserEntity user = userRepository
                .findByIdAndState(userId, State.ACTIVATED)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Cambia el estado
        user.setState(State.DESACTIVATED);
        // Registra el evento de cambio
        user.setDeletedAt(LocalDateTime.now());

        // Guarda
        userRepository.save(user);

        // Cascada lógica (no JPA cascade)
        for (PostEntity post : user.getPosts()) {
            post.setState(State.DESACTIVATED);
            post.setDeletedAt(LocalDateTime.now());
        }
    }
    // ====== ACTUALIZAR USUARIO ======
    public void updateUser(Long id, UpdateUserRequestDTO request) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getState() != State.ACTIVATED) {
            throw new IllegalStateException("User not active");
        }

        user.setUsername(request.getUsername());

        userRepository.save(user);
    }

    // ====== ACTIVAR USUARIO ======
    public void activateUser(Long userId) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setState(State.ACTIVATED);
        user.setDeletedAt(null);

        userRepository.save(user);
    }

    // ====== ACTUALIZAR ROL ======
    public void updateUserRole(Long userId, Rol rol) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRol(rol);

        userRepository.save(user);
    }

    // ====== ACTUALIZAR MEDALLA ======
    public void updateUserMedal(Long userId, Medal medal) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setMedal(medal);

        userRepository.save(user);
    }

    // ====== ACTUALIZAR PUNTUACIÓN ======
    public void updateUserPuntuation(Long userId, Integer puntuation) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPuntuation(puntuation);

        userRepository.save(user);
    }
}
