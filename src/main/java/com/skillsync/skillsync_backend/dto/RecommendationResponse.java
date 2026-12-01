package com.skillsync.skillsync_backend.dto;

import java.util.List;

public class RecommendationResponse {

    private Long userId;
    private String name;
    private String email;
    private int recommendationScore;
    private String reason;
    private List<String> matchedSkills;

    public RecommendationResponse() {
    }

    public RecommendationResponse(
            Long userId,
            String name,
            String email,
            int recommendationScore,
            String reason,
            List<String> matchedSkills) {

        this.userId = userId;
        this.name = name;
        this.email = email;
        this.recommendationScore = recommendationScore;
        this.reason = reason;
        this.matchedSkills = matchedSkills;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getRecommendationScore() {
        return recommendationScore;
    }

    public void setRecommendationScore(int recommendationScore) {
        this.recommendationScore = recommendationScore;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }
}