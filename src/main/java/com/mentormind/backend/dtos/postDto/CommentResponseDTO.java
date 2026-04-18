package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;

import java.time.LocalDateTime;

public class CommentResponseDTO {

    private final Long id;
    private final Long postId;
    private final String content;
    private final LocalDateTime createdAt;
    private final UserSummaryResponseDTO author;

    public CommentResponseDTO(Long id,
                              Long postId,
                              String content,
                              LocalDateTime createdAt,
                              UserSummaryResponseDTO author) {
        this.id = id;
        this.postId = postId;
        this.content = content;
        this.createdAt = createdAt;
        this.author = author;
    }

    public Long getId() {
        return id;
    }

    public Long getPostId() {
        return postId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public UserSummaryResponseDTO getAuthor() {
        return author;
    }
}
