package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.CareerRecommendationResponse;
import com.skillsync.skillsync_backend.dto.SkillRecommendationResponse;
import com.skillsync.skillsync_backend.service.SkillRecommendationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class SkillRecommendationController {

    private final SkillRecommendationService skillRecommendationService;

    public SkillRecommendationController(
            SkillRecommendationService skillRecommendationService) {

        this.skillRecommendationService = skillRecommendationService;
    }

    @GetMapping("/{careerRoleId}")
    public List<SkillRecommendationResponse> getRecommendations(
            @PathVariable Long careerRoleId,
            Authentication authentication) {

        return skillRecommendationService.getRecommendations(
                careerRoleId,
                authentication.getName()
        );
    }

    @GetMapping("/{careerRoleId}/learning")
    public List<CareerRecommendationResponse> getCareerRecommendations(
            @PathVariable Long careerRoleId,
            Authentication authentication) {

        return skillRecommendationService.getCareerRecommendations(
                careerRoleId,
                authentication.getName()
        );
    }
}