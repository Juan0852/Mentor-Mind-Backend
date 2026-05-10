package com.mentormind.backend.dtos.notificationDto;

import java.util.List;

public class NotificationsSummaryDTO {

    private final Long unreadCount;
    private final List<NotificationResponseDTO> notifications;

    public NotificationsSummaryDTO(Long unreadCount, List<NotificationResponseDTO> notifications) {
        this.unreadCount = unreadCount;
        this.notifications = notifications;
    }

    public Long getUnreadCount() { return unreadCount; }
    public List<NotificationResponseDTO> getNotifications() { return notifications; }
}