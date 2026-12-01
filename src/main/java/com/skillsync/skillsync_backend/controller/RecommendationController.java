package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.RecommendationResponse;
import com.skillsync.skillsync_backend.service.RecommendationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(
            RecommendationService recommendationService) {

        this.recommendationService = recommendationService;
    }

    @GetMapping
    public List<RecommendationResponse> getRecommendations(
            Authentication authentication) {

        return recommendationService.getRecommendations(
                authentication.getName()
        );
    }
}