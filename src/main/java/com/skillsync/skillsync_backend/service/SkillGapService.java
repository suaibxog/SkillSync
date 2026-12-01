package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.SkillGapResponse;
import com.skillsync.skillsync_backend.entity.CareerRole;
import com.skillsync.skillsync_backend.entity.CareerRoleSkill;
import com.skillsync.skillsync_backend.entity.SkillPriority;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.entity.UserSkill;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.CareerRoleRepository;
import com.skillsync.skillsync_backend.repository.CareerRoleSkillRepository;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.repository.UserSkillRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class SkillGapService {

    private final CareerRoleRepository careerRoleRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;
    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;

    public SkillGapService(
            CareerRoleRepository careerRoleRepository,
            CareerRoleSkillRepository careerRoleSkillRepository,
            UserRepository userRepository,
            UserSkillRepository userSkillRepository) {

        this.careerRoleRepository = careerRoleRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
    }

    public SkillGapResponse analyzeSkillGap(
            Long careerRoleId,
            String userEmail) {

        validateCareerRoleId(careerRoleId);
        validateUserEmail(userEmail);

        User user = findUser(userEmail);

        CareerRole careerRole =
                careerRoleRepository.findById(careerRoleId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Career role not found"));

        List<CareerRoleSkill> requiredSkills =
                careerRoleSkillRepository
                        .findByCareerRole_Id(careerRoleId);

        List<UserSkill> userSkills =
                userSkillRepository
                        .findByUser_Id(user.getId());

        Set<String> userSkillNames = new HashSet<>();

        for (UserSkill userSkill : userSkills) {

            if (userSkill.getSkill() == null ||
                    userSkill.getSkill().getName() == null) {
                continue;
            }

            userSkillNames.add(
                    userSkill.getSkill()
                            .getName()
                            .trim()
                            .toLowerCase(Locale.ROOT)
            );
        }

        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        double totalWeight = 0.0;
        double matchedWeight = 0.0;

        for (CareerRoleSkill requiredSkill : requiredSkills) {

            if (requiredSkill.getSkill() == null ||
                    requiredSkill.getSkill().getName() == null) {
                continue;
            }

            String skillName =
                    requiredSkill.getSkill().getName();

            double weight =
                    getPriorityWeight(requiredSkill.getPriority());

            totalWeight += weight;

            if (userSkillNames.contains(
                    skillName.trim()
                            .toLowerCase(Locale.ROOT))) {

                matchedSkills.add(skillName);
                matchedWeight += weight;

            } else {

                missingSkills.add(skillName);
            }
        }

        int totalRequiredSkills = requiredSkills.size();
        int matchedSkillCount = matchedSkills.size();
        int missingSkillCount = missingSkills.size();

        double matchPercentage = 0.0;

        if (totalWeight > 0) {
            matchPercentage =
                    (matchedWeight / totalWeight) * 100.0;
        }

        double gapPercentage =
                100.0 - matchPercentage;

        if (gapPercentage < 0) {
            gapPercentage = 0.0;
        }

        return new SkillGapResponse(
                careerRole.getId(),
                careerRole.getName(),
                matchedSkills,
                missingSkills,
                totalRequiredSkills,
                matchedSkillCount,
                missingSkillCount,
                matchPercentage,
                gapPercentage
        );
    }

    private User findUser(String userEmail) {

        return userRepository.findByEmail(userEmail.trim())
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"));
    }

    private void validateCareerRoleId(Long careerRoleId) {

        if (careerRoleId == null) {
            throw new BadRequestException(
                    "Career role id is required");
        }
    }

    private void validateUserEmail(String userEmail) {

        if (userEmail == null ||
                userEmail.trim().isEmpty()) {

            throw new BadRequestException(
                    "User email is required");
        }
    }

    private double getPriorityWeight(
            SkillPriority priority) {

        if (priority == null) {
            return 1.0;
        }

        return switch (priority) {
            case CORE -> 3.0;
            case IMPORTANT -> 2.0;
            case NICE_TO_HAVE -> 1.0;
        };
    }
}
