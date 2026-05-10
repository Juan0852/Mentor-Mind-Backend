package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.courseDto.CourseClassResponseDTO;
import com.mentormind.backend.dtos.courseDto.CourseResponseDTO;
import com.mentormind.backend.dtos.courseDto.CourseSummaryResponseDTO;
import com.mentormind.backend.dtos.courseDto.CreateCourseRequestDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.course.CourseEntity;
import com.mentormind.backend.entities.enums.State;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public final class CourseMapper {

    private CourseMapper() {
    }

    public static CourseEntity toEntity(CreateCourseRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        CourseEntity course = new CourseEntity();
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setImageUrl(dto.getImageUrl());
        course.setPrice(dto.getPrice());
        course.setMaxParticipants(dto.getMaxParticipants());
        course.setState(State.ACTIVATED);
        return course;
    }

    public static CourseResponseDTO toResponseDTO(CourseEntity course,
                                                    Long enrollmentCount,
                                                    LocalDateTime nextClassStart,
                                                    String nextClassTitle) {
        if (course == null) {
            return null;
        }

        UserSummaryResponseDTO teacherDTO = UserMapper.toUserSummaryResponseDto(course.getTeacher());
        List<CourseClassResponseDTO> classDTOs = course.getClasses() != null
                ? course.getClasses().stream()
                    .map(CourseClassMapper::toResponseDTO)
                    .collect(Collectors.toList())
                : List.of();

        return new CourseResponseDTO(
                course.getId(),
                teacherDTO,
                course.getTitle(),
                course.getDescription(),
                course.getImageUrl(),
                course.getPrice(),
                course.getMaxParticipants(),
                enrollmentCount,
                course.getState(),
                nextClassStart,
                nextClassTitle,
                classDTOs,
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }

    public static CourseSummaryResponseDTO toSummaryResponseDTO(CourseEntity course,
                                                                  Long enrollmentCount,
                                                                  LocalDateTime nextClassStart,
                                                                  String nextClassTitle) {
        if (course == null) {
            return null;
        }

        UserSummaryResponseDTO teacherDTO = UserMapper.toUserSummaryResponseDto(course.getTeacher());

        return new CourseSummaryResponseDTO(
                course.getId(),
                course.getTitle(),
                course.getImageUrl(),
                course.getPrice(),
                nextClassStart,
                nextClassTitle,
                teacherDTO,
                enrollmentCount
        );
    }
}