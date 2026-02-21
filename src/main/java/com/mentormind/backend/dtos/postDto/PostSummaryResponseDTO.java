package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;

import java.time.LocalDateTime;

/**
 * POST SUMMARY RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa una versión resumida de un post.
 *
 * Se utiliza en:
 * - Endpoint GET /posts (feed / listados)
 *
 * Contiene únicamente los datos necesarios para mostrar un listado
 * de publicaciones.
 *
 * Es inmutable.
 *
 * No incluye información completa del contenido ni datos pesados.
 *
 * Responsabilidad:
 * - Optimizar la transferencia de datos en listados.
 */
public class PostSummaryResponseDTO {

    private final Long id;
    private final String title;
    private final String contentPreview;
    private final LocalDateTime createdAt;
    private final UserSummaryResponseDTO author;

    // ====== CONSTRUCTOR  ======
    public PostSummaryResponseDTO(Long id,
                                  String title,
                                  String contentPreview,
                                  LocalDateTime createdAt,
                                  UserSummaryResponseDTO author) {
        this.id = id;
        this.title = title;
        this.contentPreview = contentPreview;
        this.createdAt = createdAt;
        this.author = author;
    }

    // ====== GETTERS  ======
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContentPreview() {
        return contentPreview;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public UserSummaryResponseDTO getAuthor() {
        return author;
    }
}

