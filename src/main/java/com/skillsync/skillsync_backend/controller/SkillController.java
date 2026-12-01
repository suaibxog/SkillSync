package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.SkillResponse;
import com.skillsync.skillsync_backend.entity.Skill;
import com.skillsync.skillsync_backend.service.SkillService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @PostMapping
    public SkillResponse createSkill(
            @RequestBody Skill skill) {

        return mapToResponse(
                skillService.createSkill(skill)
        );
    }

    @GetMapping
    public List<SkillResponse> getAllSkills() {

        return skillService.getAllSkills()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public SkillResponse getSkillById(
            @PathVariable Long id) {

        return mapToResponse(
                skillService.getSkillById(id)
        );
    }

    @PutMapping("/{id}")
    public SkillResponse updateSkill(
            @PathVariable Long id,
            @RequestBody Skill skill) {

        return mapToResponse(
                skillService.updateSkill(id, skill)
        );
    }

    @DeleteMapping("/{id}")
    public String deleteSkill(
            @PathVariable Long id) {

        skillService.deleteSkill(id);

        return "Skill deleted successfully";
    }

    private SkillResponse mapToResponse(
            Skill skill) {

        return new SkillResponse(
                skill.getId(),
                skill.getName(),
                skill.getDescription()
        );
    }
}
