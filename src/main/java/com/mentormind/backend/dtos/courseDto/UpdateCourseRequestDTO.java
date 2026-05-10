package com.mentormind.backend.dtos.courseDto;

import java.math.BigDecimal;
import java.util.List;

public class UpdateCourseRequestDTO {

    private String title;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private Integer maxParticipants;
    private List<CreateCourseRequestDTO.CourseClassRequestDTO> classes;

    public UpdateCourseRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public List<CreateCourseRequestDTO.CourseClassRequestDTO> getClasses() {
        return classes;
    }

    public void setClasses(List<CreateCourseRequestDTO.CourseClassRequestDTO> classes) {
        this.classes = classes;
    }
}