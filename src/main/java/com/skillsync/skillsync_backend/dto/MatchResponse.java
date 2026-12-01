package com.skillsync.skillsync_backend.dto;

public class MatchResponse {

    private Long userId;
    private String name;
    private String email;
    private String skillName;
    private String matchType;
    private int matchScore;

    public MatchResponse() {
    }

    public MatchResponse(
            Long userId,
            String name,
            String email,
            String skillName,
            String matchType,
            int matchScore) {

        this.userId = userId;
        this.name = name;
        this.email = email;
        this.skillName = skillName;
        this.matchType = matchType;
        this.matchScore = matchScore;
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

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getMatchType() {
        return matchType;
    }

    public void setMatchType(String matchType) {
        this.matchType = matchType;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(int matchScore) {
        this.matchScore = matchScore;
    }
}