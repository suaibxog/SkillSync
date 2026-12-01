package com.skillsync.skillsync_backend.dto;

import java.util.List;

public class NearbyUserResponse {

    private Long userId;
    private String name;
    private String headline;
    private String city;
    private String state;
    private String country;
    private Double latitude;
    private Double longitude;
    private Double distanceKm;
    private List<String> teachesSkills;
    private List<String> learnsSkills;

    public NearbyUserResponse() {
    }

    public NearbyUserResponse(
            Long userId,
            String name,
            String headline,
            String city,
            String state,
            String country,
            Double latitude,
            Double longitude,
            Double distanceKm,
            List<String> teachesSkills,
            List<String> learnsSkills) {

        this.userId = userId;
        this.name = name;
        this.headline = headline;
        this.city = city;
        this.state = state;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distanceKm = distanceKm;
        this.teachesSkills = teachesSkills;
        this.learnsSkills = learnsSkills;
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

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public List<String> getTeachesSkills() {
        return teachesSkills;
    }

    public void setTeachesSkills(List<String> teachesSkills) {
        this.teachesSkills = teachesSkills;
    }

    public List<String> getLearnsSkills() {
        return learnsSkills;
    }

    public void setLearnsSkills(List<String> learnsSkills) {
        this.learnsSkills = learnsSkills;
    }
}