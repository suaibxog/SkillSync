package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.NotificationResponse;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(
            NotificationService notificationService,
            UserRepository userRepository) {

        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<NotificationResponse> getNotifications(
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return notificationService.getNotifications(
                user.getId()
        );
    }

    @GetMapping("/unread")
    public List<NotificationResponse> getUnreadNotifications(
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return notificationService.getUnreadNotifications(
                user.getId()
        );
    }

    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return notificationService.markAsRead(
                notificationId,
                user.getId()
        );
    }

    @GetMapping("/unread/count")
    public long getUnreadCount(
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return notificationService.getUnreadCount(
                user.getId()
        );
    }

    private User getAuthenticatedUser(
            Authentication authentication) {

        if (authentication == null ||
                authentication.getName() == null ||
                authentication.getName().trim().isEmpty()) {

            throw new BadRequestException(
                    "Authentication is required");
        }

        return userRepository.findByEmail(
                        authentication.getName().trim()
                )
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"));
    }
}
