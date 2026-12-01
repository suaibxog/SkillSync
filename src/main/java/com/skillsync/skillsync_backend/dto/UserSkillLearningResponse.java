package com.skillsync.skillsync_backend.dto;

public class UserSkillLearningResponse {

    private Long id;
    private Long userId;
    private String userName;
    private Long skillId;
    private String skillName;
    private String status;

    public UserSkillLearningResponse() {
    }

    public UserSkillLearningResponse(
            Long id,
            Long userId,
            String userName,
            Long skillId,
            String skillName,
            String status) {

        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.skillId = skillId;
        this.skillName = skillName;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public Long getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getStatus() {
        return status;
    }
}
