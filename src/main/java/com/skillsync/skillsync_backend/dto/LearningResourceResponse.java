package com.skillsync.skillsync_backend.dto;

public class LearningResourceResponse {

    private String skillName;
    private String topic;
    private String description;

    public LearningResourceResponse() {
    }

    public LearningResourceResponse(
            String skillName,
            String topic,
            String description) {

        this.skillName = skillName;
        this.topic = topic;
        this.description = description;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getTopic() {
        return topic;
    }

    public String getDescription() {
        return description;
    }
}