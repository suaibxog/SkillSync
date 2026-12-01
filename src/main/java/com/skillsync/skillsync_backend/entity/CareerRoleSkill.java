package com.skillsync.skillsync_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "career_role_skills",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "career_role_id",
                                "skill_id"
                        }
                )
        }
)
public class CareerRoleSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "career_role_id",
            nullable = false
    )
    private CareerRole careerRole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "skill_id",
            nullable = false
    )
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillPriority priority;

    public CareerRoleSkill() {
    }

    public CareerRoleSkill(
            CareerRole careerRole,
            Skill skill,
            SkillPriority priority) {

        this.careerRole = careerRole;
        this.skill = skill;
        this.priority = priority;
    }

    public Long getId() {
        return id;
    }

    public CareerRole getCareerRole() {
        return careerRole;
    }

    public void setCareerRole(CareerRole careerRole) {
        this.careerRole = careerRole;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public SkillPriority getPriority() {
        return priority;
    }

    public void setPriority(SkillPriority priority) {
        this.priority = priority;
    }
}