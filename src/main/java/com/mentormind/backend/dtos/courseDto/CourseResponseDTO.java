package com.mentormind.backend.dtos.courseDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.enums.State;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CourseResponseDTO {

    private final Long id;
    private final UserSummaryResponseDTO teacher;
    private final String title;
    private final String description;
    private final String imageUrl;
    private final BigDecimal price;
    private final Integer maxParticipants;
    private final Long enrollmentCount;
    private final State state;
    private final LocalDateTime nextClassStart;
    private final String nextClassTitle;
    private final List<CourseClassResponseDTO> classes;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public CourseResponseDTO(Long id,
                              UserSummaryResponseDTO teacher,
                              String title,
                              String description,
                              String imageUrl,
                              BigDecimal price,
                              Integer maxParticipants,
                              Long enrollmentCount,
                              State state,
                              LocalDateTime nextClassStart,
                              String nextClassTitle,
                              List<CourseClassResponseDTO> classes,
                              LocalDateTime createdAt,
                              LocalDateTime updatedAt) {
        this.id = id;
        this.teacher = teacher;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.price = price;
        this.maxParticipants = maxParticipants;
        this.enrollmentCount = enrollmentCount;
        this.state = state;
        this.nextClassStart = nextClassStart;
        this.nextClassTitle = nextClassTitle;
        this.classes = classes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public UserSummaryResponseDTO getTeacher() { return teacher; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getPrice() { return price; }
    public Integer getMaxParticipants() { return maxParticipants; }
    public Long getEnrollmentCount() { return enrollmentCount; }
    public State getState() { return state; }
    public LocalDateTime getNextClassStart() { return nextClassStart; }
    public String getNextClassTitle() { return nextClassTitle; }
    public List<CourseClassResponseDTO> getClasses() { return classes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}