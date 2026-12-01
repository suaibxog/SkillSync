package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.NearbyUserResponse;
import com.skillsync.skillsync_backend.dto.UpdateLocationRequest;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/location")
public class LocationController {

    private final UserService userService;

    public LocationController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping
    public User updateLocation(
            @Valid @RequestBody UpdateLocationRequest request,
            Authentication authentication) {

        return userService.updateLocation(
                authentication.getName(),
                request
        );
    }

    @GetMapping
    public User getLocation(
            Authentication authentication) {

        return userService.getUserByEmail(
                authentication.getName()
        );
    }

    @GetMapping("/nearby")
    public List<NearbyUserResponse> getNearbyUsers(
            @RequestParam(defaultValue = "10") double radiusKm,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String type,
            Authentication authentication) {

        return userService.getNearbyUsers(
                authentication.getName(),
                radiusKm,
                skill,
                type
        );
    }
}