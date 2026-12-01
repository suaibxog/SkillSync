package com.skillsync.skillsync_backend.repository;

import com.skillsync.skillsync_backend.entity.UserSkillLearning;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserSkillLearningRepository
        extends JpaRepository<UserSkillLearning, Long> {

    Optional<UserSkillLearning> findByUser_IdAndSkill_Id(
            Long userId,
            Long skillId
    );

    List<UserSkillLearning> findByUser_Id(
            Long userId
    );
}