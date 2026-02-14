package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;

import java.time.LocalDateTime;

public class PostResponseDTO {
    private Long id;
    private String title;
    private String content;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private UserSummaryResponseDTO author;


    // ==== CONSTRUCTOR ====
    public PostResponseDTO(Long id, String title, String content, LocalDateTime createdAt, LocalDateTime updatedAt, UserSummaryResponseDTO author) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.author = author;
    }


    // ==== GETTERS ====
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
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
}
