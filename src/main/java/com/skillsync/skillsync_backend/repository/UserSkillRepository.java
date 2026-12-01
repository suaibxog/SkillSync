package com.skillsync.skillsync_backend.repository;

import com.skillsync.skillsync_backend.entity.SkillType;
import com.skillsync.skillsync_backend.entity.UserSkill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    List<UserSkill> findByUser_Id(Long userId);

    List<UserSkill> findByUser_IdAndType(Long userId, SkillType type);

    List<UserSkill> findByType(SkillType type);

    List<UserSkill> findBySkill_IdAndType(Long skillId, SkillType type);

    Page<UserSkill> findBySkill_NameContainingIgnoreCase(
            String skillName,
            Pageable pageable
    );

    Page<UserSkill> findBySkill_NameContainingIgnoreCaseAndType(
            String skillName,
            SkillType type,
            Pageable pageable
    );
}