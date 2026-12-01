package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.RecommendationResponse;
import com.skillsync.skillsync_backend.entity.ConnectionRequest;
import com.skillsync.skillsync_backend.entity.RequestStatus;
import com.skillsync.skillsync_backend.entity.SkillType;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.entity.UserSkill;
import com.skillsync.skillsync_backend.repository.ConnectionRequestRepository;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.repository.UserSkillRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class RecommendationService {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final ConnectionRequestRepository connectionRequestRepository;

    public RecommendationService(
            UserRepository userRepository,
            UserSkillRepository userSkillRepository,
            ConnectionRequestRepository connectionRequestRepository) {

        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.connectionRequestRepository = connectionRequestRepository;
    }

    public List<RecommendationResponse> getRecommendations(
            String userEmail) {

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<UserSkill> mySkills =
                userSkillRepository.findByUser_Id(
                        currentUser.getId()
                );

        List<User> allUsers = userRepository.findAll();

        List<RecommendationResponse> recommendations =
                new ArrayList<>();

        // No skills = no recommendations
        if (mySkills.isEmpty()) {
            return recommendations;
        }

        // Get current user's connection/request history
        List<ConnectionRequest> sentRequests =
                connectionRequestRepository.findBySender_Id(
                        currentUser.getId()
                );

        List<ConnectionRequest> receivedRequests =
                connectionRequestRepository.findByReceiver_Id(
                        currentUser.getId()
                );

        for (User otherUser : allUsers) {

            // Don't recommend yourself
            if (otherUser.getId().equals(currentUser.getId())) {
                continue;
            }

            /*
             * Skip users who are already connected
             * or already have a pending request
             */
            boolean alreadyConnectedOrPending = false;

            for (ConnectionRequest request : sentRequests) {

                if (request.getReceiver().getId()
                        .equals(otherUser.getId())
                        && (request.getStatus() == RequestStatus.PENDING
                        || request.getStatus() == RequestStatus.ACCEPTED)) {

                    alreadyConnectedOrPending = true;
                    break;
                }
            }

            if (!alreadyConnectedOrPending) {

                for (ConnectionRequest request : receivedRequests) {

                    if (request.getSender().getId()
                            .equals(otherUser.getId())
                            && (request.getStatus() == RequestStatus.PENDING
                            || request.getStatus() == RequestStatus.ACCEPTED)) {

                        alreadyConnectedOrPending = true;
                        break;
                    }
                }
            }

            if (alreadyConnectedOrPending) {
                continue;
            }

            // Get the other user's skills
            List<UserSkill> otherSkills =
                    userSkillRepository.findByUser_Id(
                            otherUser.getId()
                    );

            int matchingSkills = 0;

            List<String> matchedSkills = new ArrayList<>();

            /*
             * Find reciprocal TEACH <-> LEARN matches
             */
            for (UserSkill mySkill : mySkills) {

                SkillType oppositeType =
                        mySkill.getType() == SkillType.TEACH
                                ? SkillType.LEARN
                                : SkillType.TEACH;

                for (UserSkill otherSkill : otherSkills) {

                    if (otherSkill.getSkill().getId()
                            .equals(mySkill.getSkill().getId())
                            && otherSkill.getType() == oppositeType) {

                        String skillName =
                                mySkill.getSkill().getName();

                        /*
                         * Only count each matched skill once.
                         */
                        if (!matchedSkills.contains(skillName)) {

                            matchedSkills.add(skillName);

                            matchingSkills++;
                        }

                        break;
                    }
                }
            }

            // No skill match = no recommendation
            if (matchingSkills == 0) {
                continue;
            }

            // Calculate skill score
            int skillScore =
                    (matchingSkills * 100) / mySkills.size();

            // Calculate location bonus
            int locationScore = 0;

            if (currentUser.getLatitude() != null
                    && currentUser.getLongitude() != null
                    && otherUser.getLatitude() != null
                    && otherUser.getLongitude() != null) {

                double distanceKm = calculateDistanceKm(
                        currentUser.getLatitude(),
                        currentUser.getLongitude(),
                        otherUser.getLatitude(),
                        otherUser.getLongitude()
                );

                if (distanceKm <= 5) {
                    locationScore = 20;
                } else if (distanceKm <= 25) {
                    locationScore = 15;
                } else if (distanceKm <= 50) {
                    locationScore = 10;
                } else if (distanceKm <= 100) {
                    locationScore = 5;
                }
            }

            // Final recommendation score
            int score = Math.min(
                    skillScore + locationScore,
                    100
            );

            String reason;

            if (matchingSkills == 1) {
                reason = "Good skill exchange match";
            } else {
                reason = "Strong skill exchange match";
            }

            if (locationScore > 0) {
                reason += " and nearby";
            }

            recommendations.add(
                    new RecommendationResponse(
                            otherUser.getId(),
                            otherUser.getName(),
                            otherUser.getEmail(),
                            score,
                            reason,
                            matchedSkills
                    )
            );
        }

        // Highest recommendation score first
        recommendations.sort(
                Comparator.comparingInt(
                        RecommendationResponse::getRecommendationScore
                ).reversed()
        );

        return recommendations;
    }

    private double calculateDistanceKm(
            double latitude1,
            double longitude1,
            double latitude2,
            double longitude2) {

        final double earthRadiusKm = 6371.0;

        double latDistance =
                Math.toRadians(latitude2 - latitude1);

        double lonDistance =
                Math.toRadians(longitude2 - longitude1);

        double a =
                Math.sin(latDistance / 2)
                        * Math.sin(latDistance / 2)
                        + Math.cos(Math.toRadians(latitude1))
                        * Math.cos(Math.toRadians(latitude2))
                        * Math.sin(lonDistance / 2)
                        * Math.sin(lonDistance / 2);

        double c =
                2 * Math.atan2(
                        Math.sqrt(a),
                        Math.sqrt(1 - a)
                );

        return earthRadiusKm * c;
    }
}