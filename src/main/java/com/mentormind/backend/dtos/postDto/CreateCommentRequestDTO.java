package com.mentormind.backend.dtos.postDto;

import jakarta.validation.constraints.NotBlank;

public class CreateCommentRequestDTO {

    @NotBlank(message = "El comentario no puede estar vacio")
    private String content;

    public CreateCommentRequestDTO() {
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
