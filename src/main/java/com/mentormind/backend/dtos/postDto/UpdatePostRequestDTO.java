package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.entities.enums.PostType;
import com.mentormind.backend.entities.enums.PostCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * UPDATE POST REQUEST DTO
 * -----------------------------------------------------------------------------
 * Representa los datos editables de un post existente.
 *
 * Se utiliza en:
 * - Endpoint PUT /posts/{id}
 *
 * Contiene únicamente los campos que pueden ser modificados.
 *
 * IMPORTANTE:
 * - No incluye campos como author, createdAt o id.
 * - La validación y permisos se gestionan en el Service.
 *
 * Responsabilidad:
 * - Transportar datos de actualización desde el cliente.
 */
public class UpdatePostRequestDTO {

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
    public UpdatePostRequestDTO() {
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
