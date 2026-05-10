package com.mentormind.backend.dtos.courseDto;

import com.mentormind.backend.entities.enums.CourseClassType;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class CourseClassResponseDTO {

    private final Long id;
    private final String title;
    private final DayOfWeek runDay;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final CourseClassType classType;
    private final Integer orderIndex;
    private final String description;

    public CourseClassResponseDTO(Long id,
                                   String title,
                                   DayOfWeek runDay,
                                   LocalTime startTime,
                                   LocalTime endTime,
                                   CourseClassType classType,
                                   Integer orderIndex,
                                   String description) {
        this.id = id;
        this.title = title;
        this.runDay = runDay;
        this.startTime = startTime;
        this.endTime = endTime;
        this.classType = classType;
        this.orderIndex = orderIndex;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public DayOfWeek getRunDay() { return runDay; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public CourseClassType getClassType() { return classType; }
    public Integer getOrderIndex() { return orderIndex; }
    public String getDescription() { return description; }
}