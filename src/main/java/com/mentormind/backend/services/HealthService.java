package com.mentormind.backend.services;

import com.mentormind.backend.dtos.healthDto.HealthResponseDTO;
import com.mentormind.backend.dtos.healthDto.ModuleHealthResponseDTO;
import com.mentormind.backend.entities.enums.HealthModule;
import com.mentormind.backend.entities.enums.HealthStatus;
import com.mentormind.backend.repositories.FriendshipRepository;
import com.mentormind.backend.repositories.UserRepository;
import com.mentormind.backend.repositories.post.CommentRepository;
import com.mentormind.backend.repositories.post.PostReportRepository;
import com.mentormind.backend.repositories.post.PostRepository;
import com.mentormind.backend.repositories.post.PostStarRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class HealthService {

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostStarRepository postStarRepository;
    private final PostReportRepository postReportRepository;

    public HealthService(JdbcTemplate jdbcTemplate,
                         UserRepository userRepository,
                         FriendshipRepository friendshipRepository,
                         PostRepository postRepository,
                         CommentRepository commentRepository,
                         PostStarRepository postStarRepository,
                         PostReportRepository postReportRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postStarRepository = postStarRepository;
        this.postReportRepository = postReportRepository;
    }

    public HealthResponseDTO getHealth() {
        List<ModuleHealthResponseDTO> modules = Arrays.stream(HealthModule.values())
                .map(this::getModuleHealth)
                .toList();

        HealthStatus generalStatus = modules.stream()
                .anyMatch(module -> module.getStatus() == HealthStatus.DOWN)
                ? HealthStatus.DOWN
                : HealthStatus.UP;

        return new HealthResponseDTO(generalStatus, LocalDateTime.now(), modules);
    }

    public ModuleHealthResponseDTO getModuleHealth(HealthModule module) {
        return switch (module) {
            case API -> up(module, "API disponible");
            case DATABASE -> checkDatabase();
            case AUTH -> checkAuthModule();
            case USERS -> checkUsersModule();
            case POSTS -> checkPostsModule();
            case FRIENDSHIPS -> checkFriendshipsModule();
        };
    }

    private ModuleHealthResponseDTO checkDatabase() {
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (result != null && result == 1) {
                return up(HealthModule.DATABASE, "Base de datos disponible");
            }
            return down(HealthModule.DATABASE, "La base de datos no respondio correctamente");
        } catch (Exception ex) {
            return down(HealthModule.DATABASE, "No se pudo conectar con la base de datos");
        }
    }

    private ModuleHealthResponseDTO checkAuthModule() {
        try {
            userRepository.count();
            return up(HealthModule.AUTH, "Modulo de autenticacion disponible");
        } catch (Exception ex) {
            return down(HealthModule.AUTH, "El modulo de autenticacion no puede acceder a usuarios");
        }
    }

    private ModuleHealthResponseDTO checkUsersModule() {
        try {
            userRepository.count();
            return up(HealthModule.USERS, "Modulo de usuarios disponible");
        } catch (Exception ex) {
            return down(HealthModule.USERS, "El modulo de usuarios no responde correctamente");
        }
    }

    private ModuleHealthResponseDTO checkPostsModule() {
        try {
            postRepository.count();
            commentRepository.count();
            postStarRepository.count();
            postReportRepository.count();
            return up(HealthModule.POSTS, "Modulo de posts, comentarios, stars y reportes disponible");
        } catch (Exception ex) {
            return down(HealthModule.POSTS, "El modulo de posts no responde correctamente");
        }
    }

    private ModuleHealthResponseDTO checkFriendshipsModule() {
        try {
            friendshipRepository.count();
            return up(HealthModule.FRIENDSHIPS, "Modulo de amistades disponible");
        } catch (Exception ex) {
            return down(HealthModule.FRIENDSHIPS, "El modulo de amistades no responde correctamente");
        }
    }

    private ModuleHealthResponseDTO up(HealthModule module, String message) {
        return new ModuleHealthResponseDTO(module, HealthStatus.UP, message, LocalDateTime.now());
    }

    private ModuleHealthResponseDTO down(HealthModule module, String message) {
        return new ModuleHealthResponseDTO(module, HealthStatus.DOWN, message, LocalDateTime.now());
    }
}
