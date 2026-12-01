package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.UserSkillLearningResponse;
import com.skillsync.skillsync_backend.entity.SkillLearningStatus;
import com.skillsync.skillsync_backend.service.UserSkillLearningService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/learning")
public class UserSkillLearningController {

    private final UserSkillLearningService userSkillLearningService;

    public UserSkillLearningController(
            UserSkillLearningService userSkillLearningService) {

        this.userSkillLearningService =
                userSkillLearningService;
    }

    // START LEARNING
    @PostMapping("/skills/{skillId}/start")
    public UserSkillLearningResponse startLearning(
            @PathVariable Long skillId,
            Authentication authentication) {

        return userSkillLearningService.startLearning(
                skillId,
                authentication.getName()
        );
    }

    // UPDATE LEARNING STATUS
    @PutMapping("/skills/{skillId}/status")
    public UserSkillLearningResponse updateStatus(
            @PathVariable Long skillId,
            @RequestParam SkillLearningStatus status,
            Authentication authentication) {

        return userSkillLearningService.updateStatus(
                skillId,
                authentication.getName(),
                status
        );
    }

    // GET LEARNING PROGRESS
    @GetMapping
    public List<UserSkillLearningResponse> getLearningProgress(
            Authentication authentication) {

        return userSkillLearningService.getLearningProgress(
                authentication.getName()
        );
    }
}
