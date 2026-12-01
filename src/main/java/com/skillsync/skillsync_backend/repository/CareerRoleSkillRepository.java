package com.skillsync.skillsync_backend.repository;

import com.skillsync.skillsync_backend.entity.CareerRoleSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CareerRoleSkillRepository
        extends JpaRepository<CareerRoleSkill, Long> {

    List<CareerRoleSkill> findByCareerRole_Id(Long careerRoleId);

    List<CareerRoleSkill> findBySkill_Id(Long skillId);

    boolean existsByCareerRole_IdAndSkill_Id(
            Long careerRoleId,
            Long skillId
    );
}