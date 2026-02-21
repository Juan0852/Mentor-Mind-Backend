package com.mentormind.backend.dtos.postDto;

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

    private String title;
    private String content;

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
