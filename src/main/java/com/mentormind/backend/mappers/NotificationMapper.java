package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.notificationDto.NotificationResponseDTO;
import com.mentormind.backend.entities.notification.NotificationEntity;

public final class NotificationMapper {

    private NotificationMapper() {
    }

    public static NotificationResponseDTO toResponseDTO(NotificationEntity notification) {
        return new NotificationResponseDTO(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getIsRead(),
                notification.getReferenceId(),
                notification.getCreatedAt()
        );
    }
}