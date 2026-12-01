package com.skillsync.skillsync_backend.dto;

public class SearchUserResponse {

    private Long userId;
    private String name;
    private String headline;
    private String city;
    private String state;
    private String country;

    public SearchUserResponse() {
    }

    public SearchUserResponse(
            Long userId,
            String name,
            String headline,
            String city,
            String state,
            String country) {

        this.userId = userId;
        this.name = name;
        this.headline = headline;
        this.city = city;
        this.state = state;
        this.country = country;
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

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}