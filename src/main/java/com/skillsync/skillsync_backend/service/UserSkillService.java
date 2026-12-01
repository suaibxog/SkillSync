package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.entity.Skill;
import com.skillsync.skillsync_backend.entity.SkillType;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.entity.UserSkill;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.SkillRepository;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.repository.UserSkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserSkillService {

    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public UserSkillService(
            UserSkillRepository userSkillRepository,
            UserRepository userRepository,
            SkillRepository skillRepository) {

        this.userSkillRepository = userSkillRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    public UserSkill addSkillToUser(
            Long skillId,
            String userEmail,
            SkillType type) {

        validateSkillId(skillId);
        validateUserEmail(userEmail);

        if (type == null) {
            throw new BadRequestException("Skill type is required");
        }

        User user = findUser(userEmail);

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new BadRequestException("Skill not found"));

        List<UserSkill> existingSkills =
                userSkillRepository.findByUser_Id(user.getId());

        for (UserSkill existingSkill : existingSkills) {
            if (existingSkill.getSkill().getId().equals(skillId)) {
                return existingSkill;
            }
        }

        UserSkill userSkill = new UserSkill();
        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setType(type);

        return userSkillRepository.save(userSkill);
    }

    public List<UserSkill> getUserSkills(String userEmail) {

        validateUserEmail(userEmail);

        User user = findUser(userEmail);

        return userSkillRepository.findByUser_Id(user.getId());
    }

    public void removeSkillFromUser(
            Long skillId,
            String userEmail) {

        validateSkillId(skillId);
        validateUserEmail(userEmail);

        User user = findUser(userEmail);

        List<UserSkill> existingSkills =
                userSkillRepository.findByUser_Id(user.getId());

        for (UserSkill userSkill : existingSkills) {
            if (userSkill.getSkill().getId().equals(skillId)) {
                userSkillRepository.delete(userSkill);
                return;
            }
        }

        throw new BadRequestException(
                "User does not have this skill");
    }

    private User findUser(String userEmail) {

        return userRepository.findByEmail(userEmail.trim())
                .orElseThrow(() ->
                        new BadRequestException("User not found"));
    }

    private void validateSkillId(Long skillId) {

        if (skillId == null) {
            throw new BadRequestException("Skill id is required");
        }
    }

    private void validateUserEmail(String userEmail) {

        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException("User email is required");
        }
    }
}
