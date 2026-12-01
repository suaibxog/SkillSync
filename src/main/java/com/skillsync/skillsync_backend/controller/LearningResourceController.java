package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.LearningResourceResponse;
import com.skillsync.skillsync_backend.service.LearningResourceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/learning-resources")
public class LearningResourceController {

    private final LearningResourceService learningResourceService;

    public LearningResourceController(
            LearningResourceService learningResourceService) {

        this.learningResourceService = learningResourceService;
    }

    @GetMapping
    public List<LearningResourceResponse> getResources(
            @RequestParam String skill) {

        return learningResourceService.getResources(skill);
    }
}