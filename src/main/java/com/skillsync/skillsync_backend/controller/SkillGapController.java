package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.SkillGapResponse;
import com.skillsync.skillsync_backend.service.SkillGapService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skill-gap")
public class SkillGapController {

    private final SkillGapService skillGapService;

    public SkillGapController(
            SkillGapService skillGapService) {

        this.skillGapService = skillGapService;
    }

    @GetMapping("/{careerRoleId}")
    public SkillGapResponse analyzeSkillGap(
            @PathVariable Long careerRoleId,
            Authentication authentication) {

        return skillGapService.analyzeSkillGap(
                careerRoleId,
                authentication.getName()
        );
    }
}