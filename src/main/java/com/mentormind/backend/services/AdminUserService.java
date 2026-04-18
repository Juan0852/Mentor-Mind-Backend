package com.mentormind.backend.services;

import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.enums.Rol;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final UserProgressService userProgressService;

    public AdminUserService(UserRepository userRepository,
                            UserProgressService userProgressService) {
        this.userRepository = userRepository;
        this.userProgressService = userProgressService;
    }

    @Transactional
    public void activateUser(Long userId) {

        UserEntity user = findUserById(userId);

        user.setState(State.ACTIVATED);
        user.setDeletedAt(null);
    }

    @Transactional
    public void updateUserRole(Long userId, Rol rol) {

        UserEntity user = findUserById(userId);
        user.setRol(rol);
    }

    @Transactional
    public void updateUserMedal(Long userId, Medal medal) {

        UserEntity user = findUserById(userId);
        user.setMedal(medal);
    }

    @Transactional
    public void updateUserPuntuation(Long userId, Integer puntuation) {

        userProgressService.updatePuntuation(userId, puntuation);
    }

    private UserEntity findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
    }
}
