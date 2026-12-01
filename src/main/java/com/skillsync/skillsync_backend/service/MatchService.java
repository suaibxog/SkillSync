package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.MatchResponse;
import com.skillsync.skillsync_backend.entity.SkillType;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.entity.UserSkill;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.repository.UserSkillRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MatchService {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;

    public MatchService(
            UserRepository userRepository,
            UserSkillRepository userSkillRepository) {

        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
    }

    public Long getUserIdByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"))
                .getId();
    }

    public List<MatchResponse> findMatches(Long userId) {

        User currentUser = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with id: " + userId));

        List<UserSkill> mySkills =
                userSkillRepository.findByUser_Id(userId);

        Map<Long, Integer> matchCounts = new HashMap<>();
        Map<Long, User> matchedUsers = new HashMap<>();

        for (UserSkill mySkill : mySkills) {

            SkillType oppositeType =
                    mySkill.getType() == SkillType.TEACH
                            ? SkillType.LEARN
                            : SkillType.TEACH;

            List<UserSkill> matchingSkills =
                    userSkillRepository.findBySkill_IdAndType(
                            mySkill.getSkill().getId(),
                            oppositeType
                    );

            for (UserSkill matchingSkill : matchingSkills) {

                User matchedUser = matchingSkill.getUser();

                if (matchedUser.getId().equals(currentUser.getId())) {
                    continue;
                }

                Long matchedUserId = matchedUser.getId();

                matchCounts.put(
                        matchedUserId,
                        matchCounts.getOrDefault(matchedUserId, 0) + 1
                );

                matchedUsers.put(matchedUserId, matchedUser);
            }
        }

        List<MatchResponse> matches = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : matchCounts.entrySet()) {

            Long matchedUserId = entry.getKey();
            int matchingSkills = entry.getValue();

            User matchedUser = matchedUsers.get(matchedUserId);

            int totalMySkills = mySkills.size();

            int matchScore =
                    (matchingSkills * 100) / totalMySkills;

            matches.add(new MatchResponse(
                    matchedUser.getId(),
                    matchedUser.getName(),
                    matchedUser.getEmail(),
                    "Multiple Skills",
                    "SKILL_MATCH",
                    matchScore
            ));
        }

        return matches;
    }
}