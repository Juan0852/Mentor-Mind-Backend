package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.courseDto.CourseEnrollmentResponseDTO;
import com.mentormind.backend.dtos.courseDto.CourseSummaryResponseDTO;
import com.mentormind.backend.entities.course.CourseEnrollmentEntity;
import com.mentormind.backend.entities.enums.CourseEnrollmentStatus;

public final class CourseEnrollmentMapper {

    private CourseEnrollmentMapper() {
    }

    public static CourseEnrollmentResponseDTO toResponseDTO(CourseEnrollmentEntity enrollment,
                                                               CourseSummaryResponseDTO courseSummary) {
        if (enrollment == null) {
            return null;
        }

        return new CourseEnrollmentResponseDTO(
                enrollment.getId(),
                UserMapper.toUserSummaryResponseDto(enrollment.getStudent()),
                courseSummary,
                enrollment.getStatus(),
                enrollment.getCreatedAt()
        );
    }
}