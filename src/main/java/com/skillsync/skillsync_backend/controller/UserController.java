package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.NearbyUserResponse;
import com.skillsync.skillsync_backend.dto.UpdateLocationRequest;
import com.skillsync.skillsync_backend.dto.UpdateProfileRequest;
import com.skillsync.skillsync_backend.dto.UpdateUserRequest;
import com.skillsync.skillsync_backend.dto.UserProfileResponse;
import com.skillsync.skillsync_backend.dto.UserResponse;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserResponse registerUser(
            @Valid @RequestBody User user) {

        User savedUser = userService.saveUser(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail()
        );
    }

    @DeleteMapping("/{id}")
    public String deleteUser(
            @PathVariable Long id,
            Authentication authentication) {

        userService.deleteUser(
                id,
                authentication.getName()
        );

        return "User deleted successfully";
    }

    @PutMapping("/profile")
    public UserProfileResponse updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {

        User updatedUser = userService.updateProfile(
                authentication.getName(),
                request
        );

        return mapToProfileResponse(updatedUser);
    }

    @PutMapping("/profile/location")
    public UserProfileResponse updateLocation(
            @Valid @RequestBody UpdateLocationRequest request,
            Authentication authentication) {

        User updatedUser = userService.updateLocation(
                authentication.getName(),
                request
        );

        return mapToProfileResponse(updatedUser);
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {

        return userService.getAllUsers()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail()
                ))
                .toList();
    }

    @GetMapping("/nearby")
    public List<NearbyUserResponse> getNearbyUsers(
            @RequestParam Double radiusKm,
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

    @GetMapping("/{id}")
    public UserResponse getUserById(
            @PathVariable Long id) {

        User user = userService.getUserById(id);

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    @GetMapping("/profile")
    public UserProfileResponse getProfile(
            Authentication authentication) {

        User user = userService.getUserByEmail(
                authentication.getName()
        );

        return mapToProfileResponse(user);
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication) {

        User updatedUser = userService.updateUser(
                id,
                request,
                authentication.getName()
        );

        return new UserResponse(
                updatedUser.getId(),
                updatedUser.getName(),
                updatedUser.getEmail()
        );
    }

    private UserProfileResponse mapToProfileResponse(
            User user) {

        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getBio(),
                user.getHeadline(),
                user.getExperienceLevel(),
                user.getCity(),
                user.getState(),
                user.getCountry(),
                user.getLatitude(),
                user.getLongitude()
        );
    }
}
