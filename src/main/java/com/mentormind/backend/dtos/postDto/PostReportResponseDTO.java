package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.enums.PostReportReason;

import java.time.LocalDateTime;

public class PostReportResponseDTO {

    private final Long id;
    private final Long postId;
    private final PostReportReason reason;
    private final String details;
    private final LocalDateTime createdAt;
    private final UserSummaryResponseDTO reporter;

    public PostReportResponseDTO(Long id,
                                 Long postId,
                                 PostReportReason reason,
                                 String details,
                                 LocalDateTime createdAt,
                                 UserSummaryResponseDTO reporter) {
        this.id = id;
        this.postId = postId;
        this.reason = reason;
        this.details = details;
        this.createdAt = createdAt;
        this.reporter = reporter;
    }

    public Long getId() {
        return id;
    }

    public Long getPostId() {
        return postId;
    }

    public PostReportReason getReason() {
        return reason;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public UserSummaryResponseDTO getReporter() {
        return reporter;
    }
}
