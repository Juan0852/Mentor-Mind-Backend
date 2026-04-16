package com.mentormind.backend.services;

import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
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
import java.util.List;
import java.util.Objects;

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
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;

    // ====== CONSTRUCTOR ======
    public UserService(UserRepository userRepository,
                       PostRepository postRepository) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
    }

    // ====== SOFT DELETE USUARIO (AUTENTICADO O ADMIN) ======
    /**
     * Soft delete de un usuario:
     * - Cambia su estado a DESACTIVATED
     * - Marca deletedAt
     * - Desactiva también sus posts (soft delete de posts)
     *
     * Importante:
     * - No elimina físicamente la fila de la base de datos.
     */
    @Transactional
    public ApiMessageResponseDTO softDeleteUser(Long userId) {

        // 1. Buscar usuario solo si está ACTIVATED.
        //    Si no existe o ya está desactivado, lanzamos NotFoundException.
        UserEntity user = userRepository
                .findByIdAndState(userId, State.ACTIVATED)
                .orElseThrow(() ->
                        new NotFoundException("Usuario no encontrado o ya desactivado"));

        // 2. Soft delete del usuario: cambiar estado y marcar fecha de borrado lógico
        user.setState(State.DESACTIVATED);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);


        /*

        PILAS RECORDAR QUE ESTE METODO TENDRIA QUE IR EN POSTSERVICE PERO NECESITO
        QUE JUAN GIRALDO ACABE LOS POST PARA PODER AVANZAR, CUANDO YA ESTE ACABADO COLOCAR EN EL POST
        Y LLAMAR ACA.

         */
        // 3. Soft delete de los posts del usuario
        //    Opción A: usar relación user.getPosts()
        //    Opción B: pedirlos al repositorio. Aquí usamos el repositorio
        //    para no depender de cómo esté mapeada la relación JPA.


        List<PostEntity> postsActivos =
                postRepository.findByAuthorIdAndState(userId, State.ACTIVATED);

        for (PostEntity post : postsActivos) {
            post.setState(State.DESACTIVATED);
            post.setDeletedAt(LocalDateTime.now());
        }

        // Guardamos todos los cambios de posts
        postRepository.saveAll(postsActivos);

        // 4. Mensaje de respuesta
        return new ApiMessageResponseDTO("Usuario desactivado correctamente (soft delete)");
    }

    // ====== ACTUALIZAR USUARIO (PERFIL BÁSICO) ======
    /**
     * Actualiza datos básicos del usuario (por ejemplo username).
     * normalmente usando el ID del usuario autenticado.
     */
    public void updateUser(Long id, UpdateUserRequestDTO request) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario", "id", id));

        if (user.getState() != State.ACTIVATED) {
            throw new IllegalStateException("Usuario no activo");
        }

        // Si el username no cambia, no hace falta hacer nada
        if (!request.getUsername().equals(user.getUsername())) {

            boolean usernameExists =
                    userRepository.existsByUsernameAndIdNot(request.getUsername(), id);

            if (usernameExists) {
                throw new IllegalArgumentException("Ese username ya está en uso");
            }

            user.setUsername(request.getUsername());
        }

        userRepository.save(user);
    }

    // ====== ACTIVAR USUARIO (ADMIN) ======
    /**
     * Reactiva un usuario desactivado.
     * Típico uso: endpoint de admin.
     */
    public void activateUser(Long userId) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        user.setState(State.ACTIVATED);
        user.setDeletedAt(null); // borramos marca de borrado lógico

        userRepository.save(user);
    }

    // ====== ACTUALIZAR ROL (ADMIN) ======
    /**
     * Actualiza el rol de un usuario (ej: STUDENT -> TEACHER).
     * Uso típico: panel de administración.
     */
    public void updateUserRole(Long userId, Rol rol) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        user.setRol(rol);

        userRepository.save(user);
    }

    // ====== ACTUALIZAR MEDALLA ======
    /**
     * Actualiza la medalla del usuario (gamificación).
     */
    public void updateUserMedal(Long userId, Medal medal) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        user.setMedal(medal);

        userRepository.save(user);
    }

    // ====== ACTUALIZAR PUNTUACIÓN ======
    /**
     * Actualiza la puntuación del usuario.
     */
    public void updateUserPuntuation(Long userId, Integer puntuation) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        user.setPuntuation(puntuation);

        userRepository.save(user);
    }
}