package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.entities.enums.PostType;
import com.mentormind.backend.entities.enums.PostCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * CREATE POST REQUEST DTO
 * -----------------------------------------------------------------------------
 * Representa los datos necesarios para crear un nuevo post.
 *
 * Se utiliza en:
 * - Endpoint POST /posts
 *
 * Contiene únicamente los datos proporcionados por el cliente.
 *
 * IMPORTANTE:
 * - No incluye el authorId.
 * - El autor se determina en el Service a partir del usuario autenticado.
 * - No contiene lógica de negocio.
 *
 * Responsabilidad:
 * - Transportar datos desde el cliente hacia la capa Service.
 */
public class CreatePostRequestDTO {

    @NotNull(message = "Post type is required")
    private PostType postType;

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Category is required")
    private PostCategory category;

    private String imageUrl;

    @PositiveOrZero(message = "Price must be zero or greater")
    private BigDecimal price;

    @NotBlank(message = "Description is required")
    private String description;

    // ====== CONSTRUCTOR VACIO  ======
    public CreatePostRequestDTO() {
    }

    // ====== GETTERS AND SETTERS ======
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public PostType getPostType() {
        return postType;
    }

    public void setPostType(PostType postType) {
        this.postType = postType;
    }

    public PostCategory getCategory() {
        return category;
    }

    public void setCategory(PostCategory category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
