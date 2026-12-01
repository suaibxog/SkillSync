package com.skillsync.skillsync_backend.dto;

public class UserSkillResponse {

    private Long id;
    private Long userId;
    private String userName;
    private Long skillId;
    private String skillName;
    private String type;

    public UserSkillResponse() {
    }

    public UserSkillResponse(
            Long id,
            Long userId,
            String userName,
            Long skillId,
            String skillName,
            String type) {

        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.skillId = skillId;
        this.skillName = skillName;
        this.type = type;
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

    public String getType() {
        return type;
    }
}
