package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.courseDto.CourseMessageResponseDTO;
import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.course.CourseMessageEntity;

public final class CourseMessageMapper {

    private CourseMessageMapper() {
    }

    public static CourseMessageResponseDTO toResponseDTO(CourseMessageEntity message) {
        UserSummaryResponseDTO authorDTO = UserMapper.toUserSummaryResponseDto(message.getAuthor());

        return new CourseMessageResponseDTO(
                message.getId(),
                message.getCourse().getId(),
                authorDTO,
                message.getContent(),
                message.getIsPinned(),
                message.getCreatedAt(),
                message.getUpdatedAt()
        );
    }
}