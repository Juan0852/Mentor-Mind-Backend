package com.mentormind.backend.services;

import com.mentormind.backend.dtos.notificationDto.NotificationResponseDTO;
import com.mentormind.backend.entities.enums.NotificationType;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.notification.NotificationEntity;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.NotificationMapper;
import com.mentormind.backend.repositories.UserRepository;
import com.mentormind.backend.repositories.notification.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void createNotification(Long userId, NotificationType type, String title, String message, Long referenceId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        NotificationEntity notification = new NotificationEntity();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setIsRead(false);
        notification.setReferenceId(referenceId);

        notificationRepository.save(notification);
    }

    public Page<NotificationResponseDTO> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(NotificationMapper::toResponseDTO);
    }

    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        NotificationEntity notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotFoundException("Notificacion no encontrada con ID: " + notificationId));

        if (!notification.getUser().getId().equals(userId)) {
            throw new NotFoundException("Notificacion no encontrada con ID: " + notificationId);
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        List<NotificationEntity> unread = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        for (NotificationEntity notification : unread) {
            notification.setIsRead(true);
        }
        notificationRepository.saveAll(unread);
    }
}