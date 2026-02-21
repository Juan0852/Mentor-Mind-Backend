package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;

import java.time.LocalDateTime;

/**
 * POST RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa la vista completa de un post.
 *
 * Se utiliza en:
 * - Endpoint GET /posts/{id}
 *
 * Contiene toda la información necesaria para visualizar un post
 * en detalle.
 *
 * Es inmutable:
 * - Todos sus atributos son final.
 * - No contiene setters.
 *
 * No contiene lógica de negocio.
 *
 * Responsabilidad:
 * - Exponer datos hacia el exterior de forma segura y controlada.
 */
public class PostResponseDTO {
    private final Long id;
    private final String title;
    private final String content;

    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private final UserSummaryResponseDTO author;


    // ==== CONSTRUCTOR ====
    public PostResponseDTO(Long id, String title, String content, LocalDateTime createdAt, LocalDateTime updatedAt, UserSummaryResponseDTO author) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.author = author;
    }


    // ==== GETTERS ====
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public UserSummaryResponseDTO getAuthor() {
        return author;
    }
}
