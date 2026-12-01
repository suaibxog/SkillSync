package com.skillsync.skillsync_backend.dto;

import java.util.List;

public class SkillGapResponse {

    private Long careerRoleId;
    private String careerRoleName;

    private List<String> matchedSkills;
    private List<String> missingSkills;

    private int totalRequiredSkills;
    private int matchedSkillCount;
    private int missingSkillCount;

    private double matchPercentage;
    private double gapPercentage;

    public SkillGapResponse() {
    }

    public SkillGapResponse(
            Long careerRoleId,
            String careerRoleName,
            List<String> matchedSkills,
            List<String> missingSkills,
            int totalRequiredSkills,
            int matchedSkillCount,
            int missingSkillCount,
            double matchPercentage,
            double gapPercentage) {

        this.careerRoleId = careerRoleId;
        this.careerRoleName = careerRoleName;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.totalRequiredSkills = totalRequiredSkills;
        this.matchedSkillCount = matchedSkillCount;
        this.missingSkillCount = missingSkillCount;
        this.matchPercentage = matchPercentage;
        this.gapPercentage = gapPercentage;
    }

    public Long getCareerRoleId() {
        return careerRoleId;
    }

    public String getCareerRoleName() {
        return careerRoleName;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public int getTotalRequiredSkills() {
        return totalRequiredSkills;
    }

    public int getMatchedSkillCount() {
        return matchedSkillCount;
    }

    public int getMissingSkillCount() {
        return missingSkillCount;
    }

    public double getMatchPercentage() {
        return matchPercentage;
    }

    public double getGapPercentage() {
        return gapPercentage;
    }
}