package com.skillsync.skillsync_backend.repository;

import com.skillsync.skillsync_backend.entity.ConnectionRequest;
import com.skillsync.skillsync_backend.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConnectionRequestRepository
        extends JpaRepository<ConnectionRequest, Long> {

    long countBySender_IdAndStatus(
            Long senderId,
            RequestStatus status
    );

    long countByReceiver_IdAndStatus(
            Long receiverId,
            RequestStatus status
    );

    List<ConnectionRequest> findBySender_IdAndStatus(
            Long senderId,
            RequestStatus status
    );

    List<ConnectionRequest> findByReceiver_IdAndStatus(
            Long receiverId,
            RequestStatus status
    );

    Optional<ConnectionRequest> findBySender_IdAndReceiver_IdAndStatus(
            Long senderId,
            Long receiverId,
            RequestStatus status
    );

    List<ConnectionRequest> findBySender_Id(
            Long senderId
    );

    List<ConnectionRequest> findByReceiver_Id(
            Long receiverId
    );
}
