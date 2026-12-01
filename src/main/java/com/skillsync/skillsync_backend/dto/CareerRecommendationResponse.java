package com.skillsync.skillsync_backend.dto;

import java.util.List;

public class CareerRecommendationResponse {

    private String skillName;
    private String reason;
    private String priority;
    private List<LearningResourceResponse> learningResources;

    public CareerRecommendationResponse() {
    }

    public CareerRecommendationResponse(
            String skillName,
            String reason,
            String priority,
            List<LearningResourceResponse> learningResources) {

        this.skillName = skillName;
        this.reason = reason;
        this.priority = priority;
        this.learningResources = learningResources;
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

    public List<LearningResourceResponse> getLearningResources() {
        return learningResources;
    }
}