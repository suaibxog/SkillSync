package com.skillsync.skillsync_backend.repository;

import com.skillsync.skillsync_backend.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByUser_IdOrderByCreatedAtDesc(
            Long userId
    );

    List<Notification> findByUser_IdAndReadFalseOrderByCreatedAtDesc(
            Long userId
    );

    long countByUser_IdAndReadFalse(
            Long userId
    );
}

