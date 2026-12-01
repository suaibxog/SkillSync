package com.skillsync.skillsync_backend.dto;

public class CareerRoleSkillResponse {

    private Long id;
    private Long careerRoleId;
    private String careerRoleName;
    private Long skillId;
    private String skillName;
    private String priority;

    public CareerRoleSkillResponse() {
    }

    public CareerRoleSkillResponse(
            Long id,
            Long careerRoleId,
            String careerRoleName,
            Long skillId,
            String skillName,
            String priority) {

        this.id = id;
        this.careerRoleId = careerRoleId;
        this.careerRoleName = careerRoleName;
        this.skillId = skillId;
        this.skillName = skillName;
        this.priority = priority;
    }

    public Long getId() {
        return id;
    }

    public Long getCareerRoleId() {
        return careerRoleId;
    }

    public String getCareerRoleName() {
        return careerRoleName;
    }

    public Long getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getPriority() {
        return priority;
    }
}
