package com.mentormind.backend.dtos.notificationDto;

import com.mentormind.backend.entities.enums.NotificationType;

import java.time.LocalDateTime;

public class NotificationResponseDTO {

    private final Long id;
    private final NotificationType type;
    private final String title;
    private final String message;
    private final Boolean isRead;
    private final Long referenceId;
    private final LocalDateTime createdAt;

    public NotificationResponseDTO(Long id,
                                    NotificationType type,
                                    String title,
                                    String message,
                                    Boolean isRead,
                                    Long referenceId,
                                    LocalDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.message = message;
        this.isRead = isRead;
        this.referenceId = referenceId;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public NotificationType getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public Boolean getIsRead() { return isRead; }
    public Long getReferenceId() { return referenceId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}