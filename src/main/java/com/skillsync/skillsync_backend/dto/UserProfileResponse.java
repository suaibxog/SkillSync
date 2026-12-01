package com.skillsync.skillsync_backend.dto;

public class UserProfileResponse {

    private Long id;
    private String name;
    private String email;
    private String bio;
    private String headline;
    private String experienceLevel;
    private String city;
    private String state;
    private String country;
    private Double latitude;
    private Double longitude;

    public UserProfileResponse() {
    }

    public UserProfileResponse(
            Long id,
            String name,
            String email,
            String bio,
            String headline,
            String experienceLevel,
            String city,
            String state,
            String country,
            Double latitude,
            Double longitude) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.headline = headline;
        this.experienceLevel = experienceLevel;
        this.city = city;
        this.state = state;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getBio() {
        return bio;
    }

    public String getHeadline() {
        return headline;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getCountry() {
        return country;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}