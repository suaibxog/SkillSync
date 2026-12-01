package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.LoginResponse;
import com.skillsync.skillsync_backend.dto.UserResponse;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.service.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserRepository userRepository) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestParam String email,
            @RequestParam String password) {

        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestException(
                    "Email is required");
        }

        if (password == null || password.isEmpty()) {
            throw new BadRequestException(
                    "Password is required");
        }

        String normalizedEmail = email.trim();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        normalizedEmail,
                        password
                )
        );

        String token =
                jwtService.generateToken(normalizedEmail);

        return new LoginResponse(
                "Login successful",
                normalizedEmail,
                token
        );
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(
            Authentication authentication) {

        if (authentication == null ||
                authentication.getName() == null ||
                authentication.getName().trim().isEmpty()) {

            throw new BadRequestException(
                    "Authentication is required");
        }

        String email = authentication.getName();

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "User not found"));

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}