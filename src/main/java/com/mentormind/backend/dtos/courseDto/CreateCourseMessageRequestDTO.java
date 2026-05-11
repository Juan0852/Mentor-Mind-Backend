package com.mentormind.backend.dtos.courseDto;

import jakarta.validation.constraints.NotBlank;

public class CreateCourseMessageRequestDTO {

    @NotBlank(message = "El contenido del mensaje es obligatorio")
    private String content;

    public CreateCourseMessageRequestDTO() {
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}