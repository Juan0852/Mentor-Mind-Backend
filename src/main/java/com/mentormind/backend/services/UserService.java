package com.mentormind.backend.services;

import com.mentormind.backend.dtos.userDto.UpdateUserRequestDTO;
import com.mentormind.backend.dtos.userDto.UserMeResponseDTO;
import com.mentormind.backend.dtos.userDto.UserProfileResponseDTO;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.exceptions.BadRequestException;
import com.mentormind.backend.exceptions.DuplicateResourceException;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.UserMapper;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * USER SERVICE
 * -----------------------------------------------------------------------------
 * Responsabilidad:
 * - Gestión del usuario ya existente / autenticado.
 * Qué SÍ hace:
 * - Soft delete de usuarios
 * - Edición de perfil propio (username, imagen de perfil, etc.)
 * Qué NO hace:
 * - Login
 * - Registro
 * - Encriptación de contraseñas
 * - Validación de credenciales
 * - Gestión administrativa de roles, medallas o puntuación
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PostService postService;
    private final UserProgressService userProgressService;

    // ====== CONSTRUCTOR ======
    public UserService(UserRepository userRepository,
                       PostService postService,
                       UserProgressService userProgressService) {
        this.userRepository = userRepository;
        this.postService = postService;
        this.userProgressService = userProgressService;
    }

    // ====== SOFT DELETE USUARIO (AUTENTICADO O ADMIN) ======
    /**
     * Soft delete de un usuario:
     * - Cambia su estado a DESACTIVATED
     * - Marca deletedAt
     * - Desactiva también sus posts (soft delete de posts)
     * Importante:
     * - No elimina físicamente la fila de la base de datos.
     */
    @Transactional
    public void softDeleteUser(Long userId) {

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

        // 3. Soft delete de los posts del usuario
        postService.desactivarPostsDeUsuario(userId);
    }

    // ====== ACTUALIZAR USUARIO (PERFIL BÁSICO) ======
    public UserMeResponseDTO getMe(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario", "id", id));

        if (user.getState() != State.ACTIVATED) {
            throw new BadRequestException("Usuario no activo");
        }

        Integer nextRankPoints = userProgressService.getNextRankThreshold(user.getMedal());
        Double progressToNextRank = userProgressService.getProgressToNextRank(user.getPuntuation(), user.getMedal());

        return UserMapper.toUserMeResponseDto(user, nextRankPoints, progressToNextRank);
    }

    public UserProfileResponseDTO getUserProfile(Long userId) {
        UserEntity user = userRepository.findByIdAndState(userId, State.ACTIVATED)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        Integer nextRankPoints = userProgressService.getNextRankThreshold(user.getMedal());
        Double progressToNextRank = userProgressService.getProgressToNextRank(user.getPuntuation(), user.getMedal());

        return UserMapper.toUserProfileResponseDto(user, nextRankPoints, progressToNextRank);
    }

    /**
     * Actualiza datos básicos del usuario (por ejemplo username).
     * normalmente usando el ID del usuario autenticado.
     */
    public UserMeResponseDTO updateUser(Long id, UpdateUserRequestDTO request) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario", "id", id));

        if (user.getState() != State.ACTIVATED) {
            throw new BadRequestException("Usuario no activo");
        }

        String requestedUsername = request.getUsername();
        String requestedProfileImageUrl = request.getProfileImageUrl();

        if (requestedUsername != null && requestedUsername.isBlank()) {
            throw new BadRequestException("El username no puede estar vacio");
        }

        if (requestedUsername != null && !requestedUsername.equals(user.getUsername())) {

            boolean usernameExists =
                    userRepository.existsByUsernameAndIdNot(requestedUsername, id);

            if (usernameExists) {
                throw new DuplicateResourceException("Ese username ya está en uso");
            }

            user.setUsername(requestedUsername);
        }

        if (requestedProfileImageUrl != null) {
            user.setProfileImageUrl(requestedProfileImageUrl);
        }

        if (request.getDescription() != null) {
            user.setDescription(request.getDescription());
        }

        UserEntity savedUser = userRepository.save(user);

        Integer nextRankPoints = userProgressService.getNextRankThreshold(savedUser.getMedal());
        Double progressToNextRank = userProgressService.getProgressToNextRank(savedUser.getPuntuation(), savedUser.getMedal());

        return UserMapper.toUserMeResponseDto(savedUser, nextRankPoints, progressToNextRank);
    }
}
