package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.UserSkillResponse;
import com.skillsync.skillsync_backend.entity.Skill;
import com.skillsync.skillsync_backend.entity.SkillType;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.entity.UserSkill;
import com.skillsync.skillsync_backend.exception.UnauthorizedException;
import com.skillsync.skillsync_backend.repository.SkillRepository;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.repository.UserSkillRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserSkillController {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;

    public UserSkillController(
            UserRepository userRepository,
            SkillRepository skillRepository,
            UserSkillRepository userSkillRepository) {

        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
    }

    // ADD SKILL TO USER
    @PostMapping("/{userId}/skills/{skillId}")
    public String addSkillToUser(
            @PathVariable Long userId,
            @PathVariable Long skillId,
            @RequestParam SkillType type,
            Authentication authentication) {

        Long loggedInUserId = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        ).getId();

        if (!loggedInUserId.equals(userId)) {
            throw new UnauthorizedException(
                    "You can only modify your own skills"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + userId));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Skill not found with id: " + skillId));

        UserSkill userSkill = new UserSkill();

        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setType(type);

        userSkillRepository.save(userSkill);

        return "Skill added to user successfully";
    }

    // GET USER SKILLS
    @GetMapping("/{userId}/skills")
    public List<UserSkillResponse> getUserSkills(
            @PathVariable Long userId,
            @RequestParam(required = false) SkillType type,
            Authentication authentication) {

        Long loggedInUserId = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        ).getId();

        if (!loggedInUserId.equals(userId)) {
            throw new UnauthorizedException(
                    "You can only view your own skills"
            );
        }

        userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + userId));

        List<UserSkill> userSkills;

        if (type == null) {
            userSkills = userSkillRepository.findByUser_Id(userId);
        } else {
            userSkills =
                    userSkillRepository.findByUser_IdAndType(
                            userId,
                            type
                    );
        }

        return userSkills.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // REMOVE SKILL FROM USER
    @DeleteMapping("/{userId}/skills/{skillId}")
    public String removeSkillFromUser(
            @PathVariable Long userId,
            @PathVariable Long skillId,
            Authentication authentication) {

        Long loggedInUserId = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        ).getId();

        if (!loggedInUserId.equals(userId)) {
            throw new UnauthorizedException(
                    "You can only remove your own skills"
            );
        }

        List<UserSkill> userSkills =
                userSkillRepository.findByUser_Id(userId);

        UserSkill userSkill = userSkills.stream()
                .filter(us ->
                        us.getSkill().getId().equals(skillId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException(
                                "Skill is not assigned to this user"));

        userSkillRepository.delete(userSkill);

        return "Skill removed from user successfully";
    }

    // MAP ENTITY TO DTO
    private UserSkillResponse mapToResponse(
            UserSkill userSkill) {

        return new UserSkillResponse(
                userSkill.getId(),
                userSkill.getUser().getId(),
                userSkill.getUser().getName(),
                userSkill.getSkill().getId(),
                userSkill.getSkill().getName(),
                userSkill.getType().name()
        );
    }
}
