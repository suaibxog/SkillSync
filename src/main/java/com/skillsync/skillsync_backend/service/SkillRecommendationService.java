package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.CareerRecommendationResponse;
import com.skillsync.skillsync_backend.dto.LearningResourceResponse;
import com.skillsync.skillsync_backend.dto.SkillGapResponse;
import com.skillsync.skillsync_backend.dto.SkillRecommendationResponse;
import com.skillsync.skillsync_backend.entity.CareerRoleSkill;
import com.skillsync.skillsync_backend.entity.SkillPriority;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.CareerRoleSkillRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class SkillRecommendationService {

    private final SkillGapService skillGapService;
    private final LearningResourceService learningResourceService;
    private final CareerRoleSkillRepository careerRoleSkillRepository;

    public SkillRecommendationService(
            SkillGapService skillGapService,
            LearningResourceService learningResourceService,
            CareerRoleSkillRepository careerRoleSkillRepository) {

        this.skillGapService = skillGapService;
        this.learningResourceService = learningResourceService;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
    }

    public List<SkillRecommendationResponse> getRecommendations(
            Long careerRoleId,
            String userEmail) {

        validateCareerRoleId(careerRoleId);
        validateUserEmail(userEmail);

        SkillGapResponse skillGap =
                skillGapService.analyzeSkillGap(
                        careerRoleId,
                        userEmail.trim()
                );

        List<CareerRoleSkill> requiredSkills =
                careerRoleSkillRepository
                        .findByCareerRole_Id(careerRoleId);

        Map<String, SkillPriority> skillPriorityMap =
                new HashMap<>();

        for (CareerRoleSkill requiredSkill : requiredSkills) {

            if (requiredSkill.getSkill() == null ||
                    requiredSkill.getSkill().getName() == null) {
                continue;
            }

            String skillName =
                    requiredSkill.getSkill()
                            .getName()
                            .trim()
                            .toLowerCase(Locale.ROOT);

            skillPriorityMap.put(
                    skillName,
                    requiredSkill.getPriority()
            );
        }

        List<SkillRecommendationResponse> recommendations =
                new ArrayList<>();

        for (String missingSkill : skillGap.getMissingSkills()) {

            SkillPriority priority =
                    skillPriorityMap.get(
                            missingSkill
                                    .trim()
                                    .toLowerCase(Locale.ROOT)
                    );

            String priorityText =
                    convertPriority(priority);

            String reason =
                    missingSkill +
                            " is required for " +
                            skillGap.getCareerRoleName() +
                            " but is missing from your current skills.";

            recommendations.add(
                    new SkillRecommendationResponse(
                            missingSkill,
                            reason,
                            priorityText
                    )
            );
        }

        recommendations.sort(
                Comparator.comparingInt(
                        this::getPriorityOrder
                )
        );

        return recommendations;
    }

    public List<CareerRecommendationResponse> getCareerRecommendations(
            Long careerRoleId,
            String userEmail) {

        validateCareerRoleId(careerRoleId);
        validateUserEmail(userEmail);

        List<SkillRecommendationResponse> recommendations =
                getRecommendations(
                        careerRoleId,
                        userEmail
                );

        List<CareerRecommendationResponse> result =
                new ArrayList<>();

        for (SkillRecommendationResponse recommendation :
                recommendations) {

            List<LearningResourceResponse> resources =
                    learningResourceService.getResources(
                            recommendation.getSkillName()
                    );

            result.add(
                    new CareerRecommendationResponse(
                            recommendation.getSkillName(),
                            recommendation.getReason(),
                            recommendation.getPriority(),
                            resources
                    )
            );
        }

        return result;
    }

    private String convertPriority(
            SkillPriority priority) {

        if (priority == null) {
            return "MEDIUM";
        }

        return switch (priority) {
            case CORE -> "HIGH";
            case IMPORTANT -> "MEDIUM";
            case NICE_TO_HAVE -> "LOW";
        };
    }

    private int getPriorityOrder(
            SkillRecommendationResponse recommendation) {

        if (recommendation == null ||
                recommendation.getPriority() == null) {
            return 4;
        }

        return switch (recommendation.getPriority()) {
            case "HIGH" -> 1;
            case "MEDIUM" -> 2;
            case "LOW" -> 3;
            default -> 4;
        };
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
}
