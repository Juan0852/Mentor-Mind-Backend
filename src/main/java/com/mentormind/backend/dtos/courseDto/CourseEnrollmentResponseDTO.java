package com.mentormind.backend.dtos.courseDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.enums.CourseEnrollmentStatus;

import java.time.LocalDateTime;

public class CourseEnrollmentResponseDTO {

    private final Long id;
    private final UserSummaryResponseDTO student;
    private final CourseSummaryResponseDTO course;
    private final CourseEnrollmentStatus status;
    private final LocalDateTime enrolledAt;

    public CourseEnrollmentResponseDTO(Long id,
                                        UserSummaryResponseDTO student,
                                        CourseSummaryResponseDTO course,
                                        CourseEnrollmentStatus status,
                                        LocalDateTime enrolledAt) {
        this.id = id;
        this.student = student;
        this.course = course;
        this.status = status;
        this.enrolledAt = enrolledAt;
    }

    public Long getId() { return id; }
    public UserSummaryResponseDTO getStudent() { return student; }
    public CourseSummaryResponseDTO getCourse() { return course; }
    public CourseEnrollmentStatus getStatus() { return status; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }
}