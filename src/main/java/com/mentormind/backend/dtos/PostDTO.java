package com.mentormind.backend.dtos;

import java.time.LocalDateTime;

public class PostDTO {

    /// Datos del Post
    private Long id;
    private String title;
    private String content;


    /// Auditoría
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime stateChangedAt;


    /// Información del Usuario
    private AuthorDTO author;


    // Metadatos cuando se creen las entidades de StarsEntity y CommentsEntity
}
