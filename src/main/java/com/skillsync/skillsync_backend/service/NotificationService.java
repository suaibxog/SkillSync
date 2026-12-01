package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.NotificationResponse;
import com.skillsync.skillsync_backend.entity.Notification;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.NotificationRepository;
import com.skillsync.skillsync_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public Notification createNotification(
            Long userId,
            String message) {

        validateUserId(userId);

        if (message == null || message.trim().isEmpty()) {
            throw new BadRequestException(
                    "Notification message is required");
        }

        User user = findUserById(userId);

        Notification notification = new Notification(
                user,
                message.trim(),
                false,
                LocalDateTime.now()
        );

        return notificationRepository.save(notification);
    }

    public List<NotificationResponse> getNotifications(
            Long userId) {

        validateUserId(userId);

        return notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<NotificationResponse> getUnreadNotifications(
            Long userId) {

        validateUserId(userId);

        return notificationRepository
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public NotificationResponse markAsRead(
            Long notificationId,
            Long userId) {

        validateNotificationId(notificationId);
        validateUserId(userId);

        Notification notification =
                notificationRepository.findById(notificationId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new BadRequestException(
                    "You cannot modify this notification");
        }

        notification.setRead(true);

        Notification savedNotification =
                notificationRepository.save(notification);

        return toResponse(savedNotification);
    }

    public long getUnreadCount(Long userId) {

        validateUserId(userId);

        return notificationRepository
                .countByUser_IdAndReadFalse(userId);
    }

    private User findUserById(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"));
    }

    private void validateUserId(Long userId) {

        if (userId == null) {
            throw new BadRequestException(
                    "User id is required");
        }
    }

    private void validateNotificationId(
            Long notificationId) {

        if (notificationId == null) {
            throw new BadRequestException(
                    "Notification id is required");
        }
    }

    private NotificationResponse toResponse(
            Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
