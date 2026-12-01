package com.skillsync.skillsync_backend.dto;

public class SkillRecommendationResponse {

    private String skillName;
    private String reason;
    private String priority;

    public SkillRecommendationResponse() {
    }

    public SkillRecommendationResponse(
            String skillName,
            String reason,
            String priority) {

        this.skillName = skillName;
        this.reason = reason;
        this.priority = priority;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getReason() {
        return reason;
    }

    public String getPriority() {
        return priority;
    }
}