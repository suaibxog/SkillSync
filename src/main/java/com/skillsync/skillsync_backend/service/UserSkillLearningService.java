package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.UserSkillLearningResponse;
import com.skillsync.skillsync_backend.entity.Skill;
import com.skillsync.skillsync_backend.entity.SkillLearningStatus;
import com.skillsync.skillsync_backend.entity.SkillType;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.entity.UserSkillLearning;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.SkillRepository;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.repository.UserSkillLearningRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserSkillLearningService {

    private final UserSkillLearningRepository userSkillLearningRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillService userSkillService;

    public UserSkillLearningService(
            UserSkillLearningRepository userSkillLearningRepository,
            UserRepository userRepository,
            SkillRepository skillRepository,
            UserSkillService userSkillService) {

        this.userSkillLearningRepository = userSkillLearningRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillService = userSkillService;
    }

    public UserSkillLearningResponse startLearning(
            Long skillId,
            String userEmail) {

        validateSkillId(skillId);
        validateUserEmail(userEmail);

        User user = findUser(userEmail);

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new BadRequestException("Skill not found"));

        UserSkillLearning existing =
                userSkillLearningRepository
                        .findByUser_IdAndSkill_Id(
                                user.getId(),
                                skillId
                        )
                        .orElse(null);

        if (existing != null) {
            return mapToResponse(existing);
        }

        UserSkillLearning learning = new UserSkillLearning();
        learning.setUser(user);
        learning.setSkill(skill);
        learning.setStatus(SkillLearningStatus.IN_PROGRESS);

        UserSkillLearning saved =
                userSkillLearningRepository.save(learning);

        return mapToResponse(saved);
    }

    public UserSkillLearningResponse updateStatus(
            Long skillId,
            String userEmail,
            SkillLearningStatus status) {

        validateSkillId(skillId);
        validateUserEmail(userEmail);

        if (status == null) {
            throw new BadRequestException(
                    "Learning status is required");
        }

        User user = findUser(userEmail);

        UserSkillLearning learning =
                userSkillLearningRepository
                        .findByUser_IdAndSkill_Id(
                                user.getId(),
                                skillId
                        )
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Learning record not found"));

        learning.setStatus(status);

        UserSkillLearning savedLearning =
                userSkillLearningRepository.save(learning);

        if (status == SkillLearningStatus.COMPLETED) {
            userSkillService.addSkillToUser(
                    skillId,
                    userEmail.trim(),
                    SkillType.LEARN
            );
        }

        return mapToResponse(savedLearning);
    }

    public List<UserSkillLearningResponse> getLearningProgress(
            String userEmail) {

        validateUserEmail(userEmail);

        User user = findUser(userEmail);

        return userSkillLearningRepository
                .findByUser_Id(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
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

    private UserSkillLearningResponse mapToResponse(
            UserSkillLearning learning) {

        return new UserSkillLearningResponse(
                learning.getId(),
                learning.getUser().getId(),
                learning.getUser().getName(),
                learning.getSkill().getId(),
                learning.getSkill().getName(),
                learning.getStatus().name()
        );
    }
}
