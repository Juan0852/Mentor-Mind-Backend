package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.courseDto.CourseClassResponseDTO;
import com.mentormind.backend.dtos.courseDto.CreateCourseRequestDTO;
import com.mentormind.backend.entities.course.CourseClassEntity;
import com.mentormind.backend.entities.course.CourseEntity;

public final class CourseClassMapper {

    private CourseClassMapper() {
    }

    public static CourseClassEntity toEntity(CreateCourseRequestDTO.CourseClassRequestDTO dto, CourseEntity course) {
        if (dto == null) {
            return null;
        }

        CourseClassEntity entity = new CourseClassEntity();
        entity.setCourse(course);
        entity.setTitle(dto.getTitle());
        entity.setRunDay(dto.getRunDay());
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setClassType(dto.getClassType());
        entity.setOrderIndex(dto.getOrderIndex());
        entity.setDescription(dto.getDescription());
        return entity;
    }

    public static CourseClassResponseDTO toResponseDTO(CourseClassEntity entity) {
        if (entity == null) {
            return null;
        }

        return new CourseClassResponseDTO(
                entity.getId(),
                entity.getTitle(),
                entity.getRunDay(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getClassType(),
                entity.getOrderIndex(),
                entity.getDescription()
        );
    }
}