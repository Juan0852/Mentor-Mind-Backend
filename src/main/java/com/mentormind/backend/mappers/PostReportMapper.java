package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.postDto.CreatePostReportRequestDTO;
import com.mentormind.backend.dtos.postDto.PostReportResponseDTO;
import com.mentormind.backend.entities.post.PostEntity;
import com.mentormind.backend.entities.post.PostReportEntity;
import com.mentormind.backend.entities.user.UserEntity;

public final class PostReportMapper {

    private PostReportMapper() {
    }

    public static PostReportEntity toEntity(CreatePostReportRequestDTO dto,
                                            PostEntity post,
                                            UserEntity reporter) {
        PostReportEntity report = new PostReportEntity();
        report.setPost(post);
        report.setReporter(reporter);
        report.setReason(dto.getReason());
        report.setDetails(dto.getDetails());
        return report;
    }

    public static PostReportResponseDTO toPostReportResponseDTO(PostReportEntity report) {
        return new PostReportResponseDTO(
                report.getId(),
                report.getPost().getId(),
                report.getReason(),
                report.getDetails(),
                report.getCreatedAt(),
                UserMapper.toUserSummaryResponseDto(report.getReporter())
        );
    }
}
