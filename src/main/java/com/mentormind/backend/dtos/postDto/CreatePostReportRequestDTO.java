package com.mentormind.backend.dtos.postDto;

import com.mentormind.backend.entities.enums.PostReportReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreatePostReportRequestDTO {

    @NotNull(message = "Report reason is required")
    private PostReportReason reason;

    @Size(max = 1000, message = "Report details cannot exceed 1000 characters")
    private String details;

    public CreatePostReportRequestDTO() {
    }

    public PostReportReason getReason() {
        return reason;
    }

    public void setReason(PostReportReason reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
