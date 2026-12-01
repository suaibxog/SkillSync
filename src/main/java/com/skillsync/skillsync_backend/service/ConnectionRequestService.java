package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.ConnectionResponse;
import com.skillsync.skillsync_backend.entity.ConnectionRequest;
import com.skillsync.skillsync_backend.entity.RequestStatus;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.ConnectionRequestRepository;
import com.skillsync.skillsync_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ConnectionRequestService {

    private final ConnectionRequestRepository connectionRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ConnectionRequestService(
            ConnectionRequestRepository connectionRequestRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.connectionRequestRepository = connectionRequestRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public ConnectionRequest sendRequest(
            String senderEmail,
            Long receiverId) {

        validateEmail(senderEmail);
        validateUserId(receiverId);

        User sender = findUserByEmail(senderEmail);

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Receiver not found with id: " + receiverId));

        if (sender.getId().equals(receiver.getId())) {
            throw new BadRequestException(
                    "You cannot send a request to yourself");
        }

        if (connectionRequestRepository
                .findBySender_IdAndReceiver_IdAndStatus(
                        sender.getId(),
                        receiver.getId(),
                        RequestStatus.PENDING)
                .isPresent()) {

            throw new BadRequestException(
                    "A pending request already exists");
        }

        ConnectionRequest request = new ConnectionRequest();

        request.setSender(sender);
        request.setReceiver(receiver);
        request.setStatus(RequestStatus.PENDING);

        ConnectionRequest savedRequest =
                connectionRequestRepository.save(request);

        notificationService.createNotification(
                receiver.getId(),
                sender.getName()
                        + " sent you a connection request"
        );

        return savedRequest;
    }

    public ConnectionRequest acceptRequest(
            Long requestId,
            String receiverEmail) {

        validateRequestId(requestId);
        validateEmail(receiverEmail);

        ConnectionRequest request =
                findRequestById(requestId);

        User receiver = findUserByEmail(receiverEmail);

        if (!request.getReceiver().getId().equals(receiver.getId())) {
            throw new BadRequestException(
                    "Only the receiver can accept this request");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException(
                    "Only pending requests can be accepted");
        }

        request.setStatus(RequestStatus.ACCEPTED);

        ConnectionRequest savedRequest =
                connectionRequestRepository.save(request);

        notificationService.createNotification(
                request.getSender().getId(),
                receiver.getName()
                        + " accepted your connection request"
        );

        return savedRequest;
    }

    public ConnectionRequest rejectRequest(
            Long requestId,
            String receiverEmail) {

        validateRequestId(requestId);
        validateEmail(receiverEmail);

        ConnectionRequest request =
                findRequestById(requestId);

        User receiver = findUserByEmail(receiverEmail);

        if (!request.getReceiver().getId().equals(receiver.getId())) {
            throw new BadRequestException(
                    "Only the receiver can reject this request");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException(
                    "Only pending requests can be rejected");
        }

        request.setStatus(RequestStatus.REJECTED);

        ConnectionRequest savedRequest =
                connectionRequestRepository.save(request);

        notificationService.createNotification(
                request.getSender().getId(),
                receiver.getName()
                        + " rejected your connection request"
        );

        return savedRequest;
    }

    public List<ConnectionRequest> getSentRequests(
            String senderEmail) {

        validateEmail(senderEmail);

        User sender = findUserByEmail(senderEmail);

        return connectionRequestRepository.findBySender_Id(
                sender.getId()
        );
    }

    public List<ConnectionRequest> getReceivedRequests(
            String receiverEmail) {

        validateEmail(receiverEmail);

        User receiver = findUserByEmail(receiverEmail);

        return connectionRequestRepository.findByReceiver_Id(
                receiver.getId()
        );
    }

    public List<ConnectionResponse> getConnections(
            String userEmail) {

        validateEmail(userEmail);

        User user = findUserByEmail(userEmail);

        List<ConnectionRequest> sentConnections =
                connectionRequestRepository
                        .findBySender_IdAndStatus(
                                user.getId(),
                                RequestStatus.ACCEPTED
                        );

        List<ConnectionRequest> receivedConnections =
                connectionRequestRepository
                        .findByReceiver_IdAndStatus(
                                user.getId(),
                                RequestStatus.ACCEPTED
                        );

        Map<Long, ConnectionResponse> connectionMap =
                new LinkedHashMap<>();

        for (ConnectionRequest request : sentConnections) {

            User connectedUser = request.getReceiver();

            connectionMap.put(
                    connectedUser.getId(),
                    new ConnectionResponse(
                            connectedUser.getId(),
                            connectedUser.getName(),
                            connectedUser.getEmail()
                    )
            );
        }

        for (ConnectionRequest request : receivedConnections) {

            User connectedUser = request.getSender();

            connectionMap.put(
                    connectedUser.getId(),
                    new ConnectionResponse(
                            connectedUser.getId(),
                            connectedUser.getName(),
                            connectedUser.getEmail()
                    )
            );
        }

        return new ArrayList<>(
                connectionMap.values()
        );
    }

    public long getConnectionCount(
            String userEmail) {

        validateEmail(userEmail);

        User user = findUserByEmail(userEmail);

        long sentCount =
                connectionRequestRepository
                        .countBySender_IdAndStatus(
                                user.getId(),
                                RequestStatus.ACCEPTED
                        );

        long receivedCount =
                connectionRequestRepository
                        .countByReceiver_IdAndStatus(
                                user.getId(),
                                RequestStatus.ACCEPTED
                        );

        return sentCount + receivedCount;
    }

    private User findUserByEmail(String email) {

        return userRepository.findByEmail(email.trim())
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"));
    }

    private ConnectionRequest findRequestById(
            Long requestId) {

        return connectionRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Request not found with id: "
                                        + requestId));
    }

    private void validateEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestException(
                    "User email is required");
        }
    }

    private void validateUserId(Long userId) {

        if (userId == null) {
            throw new BadRequestException(
                    "Receiver id is required");
        }
    }

    private void validateRequestId(Long requestId) {

        if (requestId == null) {
            throw new BadRequestException(
                    "Request id is required");
        }
    }
}
