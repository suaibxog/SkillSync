package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.entity.ConnectionRequest;
import com.skillsync.skillsync_backend.service.ConnectionRequestService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class ConnectionRequestController {

    private final ConnectionRequestService connectionRequestService;

    public ConnectionRequestController(
            ConnectionRequestService connectionRequestService) {

        this.connectionRequestService = connectionRequestService;
    }

    @PostMapping("/{receiverId}")
    public ConnectionRequest sendRequest(
            @PathVariable Long receiverId,
            Authentication authentication) {

        return connectionRequestService.sendRequest(
                authentication.getName(),
                receiverId
        );
    }

    @PatchMapping("/{requestId}/accept")
    public ConnectionRequest acceptRequest(
            @PathVariable Long requestId,
            Authentication authentication) {

        return connectionRequestService.acceptRequest(
                requestId,
                authentication.getName()
        );
    }

    @PatchMapping("/{requestId}/reject")
    public ConnectionRequest rejectRequest(
            @PathVariable Long requestId,
            Authentication authentication) {

        return connectionRequestService.rejectRequest(
                requestId,
                authentication.getName()
        );
    }

    @GetMapping("/sent")
    public List<ConnectionRequest> getSentRequests(
            Authentication authentication) {

        return connectionRequestService.getSentRequests(
                authentication.getName()
        );
    }

    @GetMapping("/received")
    public List<ConnectionRequest> getReceivedRequests(
            Authentication authentication) {

        return connectionRequestService.getReceivedRequests(
                authentication.getName()
        );
    }
}
