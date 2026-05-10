package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.dtos.courseDto.CourseSummaryResponseDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.enums.PostCategory;
import com.mentormind.backend.entities.enums.PostType;

import java.math.BigDecimal;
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
 * Nota:
 * - category puede ser null cuando el post es de tipo COURSE_ANNOUNCEMENT,
 *   ya que los cursos no tienen categoría (se crean via POST /courses).
 *
 * No incluye información completa del contenido ni datos pesados.
 *
 * Responsabilidad:
 * - Optimizar la transferencia de datos en listados.
 */
public class PostSummaryResponseDTO {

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
    private final UserSummaryResponseDTO author;
    private final CourseSummaryResponseDTO course;

    // ====== CONSTRUCTOR  ======
    public PostSummaryResponseDTO(Long id,
                                  PostType postType,
                                  String title,
                                  PostCategory category,
                                  String imageUrl,
                                  BigDecimal price,
                                  String description,
                                  Long commentCount,
                                  Long starCount,
                                  LocalDateTime createdAt,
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
        this.author = author;
        this.course = course;
    }

    // ====== GETTERS  ======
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

    public UserSummaryResponseDTO getAuthor() {
        return author;
    }

    public CourseSummaryResponseDTO getCourse() {
        return course;
    }
}
