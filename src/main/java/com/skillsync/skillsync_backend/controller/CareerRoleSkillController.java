package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.CareerRoleSkillRequest;
import com.skillsync.skillsync_backend.dto.CareerRoleSkillResponse;
import com.skillsync.skillsync_backend.service.CareerRoleSkillService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/career-roles")
public class CareerRoleSkillController {

    private final CareerRoleSkillService careerRoleSkillService;

    public CareerRoleSkillController(
            CareerRoleSkillService careerRoleSkillService) {

        this.careerRoleSkillService = careerRoleSkillService;
    }

    @PostMapping("/{careerRoleId}/skills/{skillId}")
    public CareerRoleSkillResponse addSkillToCareerRole(
            @PathVariable Long careerRoleId,
            @PathVariable Long skillId,
            @RequestBody CareerRoleSkillRequest request) {

        return careerRoleSkillService.addSkillToCareerRole(
                careerRoleId,
                skillId,
                request.getPriority()
        );
    }

    @GetMapping("/{careerRoleId}/skills")
    public List<CareerRoleSkillResponse> getRequiredSkills(
            @PathVariable Long careerRoleId) {

        return careerRoleSkillService.getRequiredSkills(
                careerRoleId
        );
    }
}
