package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.dtos.courseDto.CourseSummaryResponseDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.enums.PostCategory;
import com.mentormind.backend.entities.enums.PostType;

import java.math.BigDecimal;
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
 * Nota:
 * - category puede ser null cuando el post es de tipo COURSE_ANNOUNCEMENT,
 *   ya que los cursos no tienen categoría (se crean via POST /courses).
 *
 * No contiene lógica de negocio.
 *
 * Responsabilidad:
 * - Exponer datos hacia el exterior de forma segura y controlada.
 */
public class PostResponseDTO {
    private final Long id;
    private final PostType postType;
    private final String title;
    private final PostCategory category;
    private final String imageUrl;
    private final BigDecimal price;
    private final String description;
    private final Long commentCount;
    private final Long starCount;

    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private final UserSummaryResponseDTO author;

    private final CourseSummaryResponseDTO course;


    // ==== CONSTRUCTOR ====
    public PostResponseDTO(Long id,
                           PostType postType,
                           String title,
                           PostCategory category,
                           String imageUrl,
                           BigDecimal price,
                           String description,
                           Long commentCount,
                           Long starCount,
                           LocalDateTime createdAt,
                           LocalDateTime updatedAt,
                           UserSummaryResponseDTO author,
                           CourseSummaryResponseDTO course) {
        this.id = id;
        this.postType = postType;
        this.title = title;
        this.category = category;
        this.imageUrl = imageUrl;
        this.price = price;
        this.description = description;
        this.commentCount = commentCount;
        this.starCount = starCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.author = author;
        this.course = course;
    }


    // ==== GETTERS ====
    public Long getId() {
        return id;
    }

    public PostType getPostType() {
        return postType;
    }

    public String getTitle() {
        return title;
    }

    public PostCategory getCategory() {
        return category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public Long getCommentCount() {
        return commentCount;
    }

    public Long getStarCount() {
        return starCount;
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

    public CourseSummaryResponseDTO getCourse() {
        return course;
    }
}
