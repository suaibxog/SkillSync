package com.skillsync.skillsync_backend.dto;

import com.skillsync.skillsync_backend.entity.SkillPriority;

public class CareerRoleSkillRequest {

    private SkillPriority priority;

    public CareerRoleSkillRequest() {
    }

    public SkillPriority getPriority() {
        return priority;
    }

    public void setPriority(SkillPriority priority) {
        this.priority = priority;
    }
}