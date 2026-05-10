package com.mentormind.backend.dtos.courseDto;

import com.mentormind.backend.entities.enums.CourseClassType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public class CreateCourseRequestDTO {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private String imageUrl;

    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price must be zero or greater")
    private BigDecimal price;

    private Integer maxParticipants;

    @NotNull(message = "Classes are required")
    @Valid
    private List<CourseClassRequestDTO> classes;

    public CreateCourseRequestDTO() {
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

    public List<CourseClassRequestDTO> getClasses() {
        return classes;
    }

    public void setClasses(List<CourseClassRequestDTO> classes) {
        this.classes = classes;
    }

    public static class CourseClassRequestDTO {

        @NotBlank(message = "Class title is required")
        private String title;

        @NotNull(message = "Run day is required")
        private DayOfWeek runDay;

        @NotNull(message = "Start time is required")
        private LocalTime startTime;

        @NotNull(message = "End time is required")
        private LocalTime endTime;

        @NotNull(message = "Class type is required")
        private CourseClassType classType;

        @NotNull(message = "Order index is required")
        private Integer orderIndex;

        private String description;

        public CourseClassRequestDTO() {
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public DayOfWeek getRunDay() {
            return runDay;
        }

        public void setRunDay(DayOfWeek runDay) {
            this.runDay = runDay;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalTime startTime) {
            this.startTime = startTime;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalTime endTime) {
            this.endTime = endTime;
        }

        public CourseClassType getClassType() {
            return classType;
        }

        public void setClassType(CourseClassType classType) {
            this.classType = classType;
        }

        public Integer getOrderIndex() {
            return orderIndex;
        }

        public void setOrderIndex(Integer orderIndex) {
            this.orderIndex = orderIndex;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}