package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.ConnectionResponse;
import com.skillsync.skillsync_backend.service.ConnectionRequestService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/connections")
public class ConnectionController {

    private final ConnectionRequestService connectionRequestService;

    public ConnectionController(
            ConnectionRequestService connectionRequestService) {

        this.connectionRequestService = connectionRequestService;
    }

    @GetMapping
    public List<ConnectionResponse> getConnections(
            Authentication authentication) {

        return connectionRequestService.getConnections(
                authentication.getName()
        );
    }

    @GetMapping("/count")
    public long getConnectionCount(
            Authentication authentication) {

        return connectionRequestService.getConnectionCount(
                authentication.getName()
        );
    }
}