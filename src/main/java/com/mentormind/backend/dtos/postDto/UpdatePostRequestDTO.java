package com.mentormind.backend.dtos.postDto;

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

    private String title;
    private String content;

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
