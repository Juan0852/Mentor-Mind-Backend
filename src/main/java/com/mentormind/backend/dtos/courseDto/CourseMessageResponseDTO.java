package com.mentormind.backend.dtos.courseDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;

import java.time.LocalDateTime;

public class CourseMessageResponseDTO {

    private final Long id;
    private final Long courseId;
    private final UserSummaryResponseDTO author;
    private final String content;
    private final Boolean isPinned;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public CourseMessageResponseDTO(Long id,
                                     Long courseId,
                                     UserSummaryResponseDTO author,
                                     String content,
                                     Boolean isPinned,
                                     LocalDateTime createdAt,
                                     LocalDateTime updatedAt) {
        this.id = id;
        this.courseId = courseId;
        this.author = author;
        this.content = content;
        this.isPinned = isPinned;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public Long getCourseId() { return courseId; }
    public UserSummaryResponseDTO getAuthor() { return author; }
    public String getContent() { return content; }
    public Boolean getIsPinned() { return isPinned; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}