package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.NearbyUserResponse;
import com.skillsync.skillsync_backend.dto.UpdateLocationRequest;
import com.skillsync.skillsync_backend.dto.UpdateProfileRequest;
import com.skillsync.skillsync_backend.dto.UpdateUserRequest;
import com.skillsync.skillsync_backend.entity.SkillType;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.entity.UserSkill;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.exception.EmailAlreadyExistsException;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.repository.UserSkillRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserSkillRepository userSkillRepository;

    public UserService(
            UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder,
            UserSkillRepository userSkillRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userSkillRepository = userSkillRepository;
    }

    public User updateProfile(
            String email,
            UpdateProfileRequest request) {

        validateUserEmail(email);

        if (request == null) {
            throw new BadRequestException(
                    "Profile details are required");
        }

        User user = findUser(email);

        user.setBio(request.getBio());
        user.setHeadline(request.getHeadline());
        user.setExperienceLevel(request.getExperienceLevel());
        user.setCity(request.getCity());
        user.setState(request.getState());
        user.setCountry(request.getCountry());
        user.setLatitude(request.getLatitude());
        user.setLongitude(request.getLongitude());

        return userRepository.save(user);
    }

    public void deleteUser(
            Long id,
            String loggedInEmail) {

        if (id == null) {
            throw new BadRequestException(
                    "User id is required");
        }

        validateUserEmail(loggedInEmail);

        User user = findUserById(id);

        if (!user.getEmail().equalsIgnoreCase(loggedInEmail.trim())) {
            throw new BadRequestException(
                    "You can only delete your own account");
        }

        userRepository.delete(user);
    }

    public User getUserById(Long id) {

        if (id == null) {
            throw new BadRequestException(
                    "User id is required");
        }

        return findUserById(id);
    }

    public User saveUser(User user) {

        if (user == null) {
            throw new BadRequestException(
                    "User is required");
        }

        String email = user.getEmail().trim();

        if (userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException(
                    "Email already exists: " + email);
        }

        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    public User getUserByEmail(String email) {

        validateUserEmail(email);

        return findUser(email);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUser(
            Long id,
            UpdateUserRequest request,
            String loggedInEmail) {

        if (id == null) {
            throw new BadRequestException(
                    "User id is required");
        }

        validateUserEmail(loggedInEmail);

        if (request == null) {
            throw new BadRequestException(
                    "User details are required");
        }

        User user = findUserById(id);

        if (!user.getEmail().equalsIgnoreCase(loggedInEmail.trim())) {
            throw new BadRequestException(
                    "You can only update your own account");
        }

        if (request.getName() == null ||
                request.getName().trim().isEmpty()) {

            throw new BadRequestException(
                    "Name is required");
        }

        if (request.getEmail() == null ||
                request.getEmail().trim().isEmpty()) {

            throw new BadRequestException(
                    "Email is required");
        }

        String newEmail = request.getEmail().trim();

        if (!user.getEmail().equalsIgnoreCase(newEmail)
                && userRepository.findByEmail(newEmail).isPresent()) {

            throw new EmailAlreadyExistsException(
                    "Email already exists: " + newEmail);
        }

        user.setName(request.getName().trim());
        user.setEmail(newEmail);

        return userRepository.save(user);
    }

    public User updateLocation(
            String email,
            UpdateLocationRequest request) {

        validateUserEmail(email);

        if (request == null) {
            throw new BadRequestException(
                    "Location details are required");
        }

        User user = findUser(email);

        user.setCity(request.getCity());
        user.setState(request.getState());
        user.setCountry(request.getCountry());
        user.setLatitude(request.getLatitude());
        user.setLongitude(request.getLongitude());

        return userRepository.save(user);
    }

    public double calculateDistanceKm(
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

    public List<NearbyUserResponse> getNearbyUsers(
            String email,
            double radiusKm,
            String skill,
            String type) {

        validateUserEmail(email);

        if (radiusKm <= 0 || radiusKm > 500) {
            throw new BadRequestException(
                    "Radius must be between 1 and 500 km");
        }

        String normalizedType = null;

        if (type != null && !type.isBlank()) {

            normalizedType =
                    type.trim().toUpperCase(Locale.ROOT);

            try {
                SkillType.valueOf(normalizedType);
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException(
                        "Type must be TEACH or LEARN");
            }
        }

        User currentUser = findUser(email);

        if (currentUser.getLatitude() == null
                || currentUser.getLongitude() == null) {

            throw new BadRequestException(
                    "Please update your location first");
        }

        List<User> allUsers = userRepository.findAll();

        List<NearbyUserResponse> nearbyUsers =
                new ArrayList<>();

        for (User user : allUsers) {

            if (user.getId().equals(currentUser.getId())) {
                continue;
            }

            if (user.getLatitude() == null
                    || user.getLongitude() == null) {
                continue;
            }

            double distanceKm =
                    calculateDistanceKm(
                            currentUser.getLatitude(),
                            currentUser.getLongitude(),
                            user.getLatitude(),
                            user.getLongitude()
                    );

            if (distanceKm > radiusKm) {
                continue;
            }

            List<UserSkill> userSkills =
                    userSkillRepository.findByUser_Id(
                            user.getId());

            if (skill != null && !skill.isBlank()) {

                String normalizedSkill = skill.trim();

                boolean hasSkill = false;

                for (UserSkill userSkill : userSkills) {

                    if (userSkill.getSkill() == null
                            || userSkill.getSkill().getName() == null
                            || userSkill.getType() == null) {
                        continue;
                    }

                    boolean skillMatches =
                            userSkill.getSkill()
                                    .getName()
                                    .equalsIgnoreCase(
                                            normalizedSkill);

                    boolean typeMatches =
                            normalizedType == null
                                    || userSkill.getType()
                                    .name()
                                    .equalsIgnoreCase(
                                            normalizedType);

                    if (skillMatches && typeMatches) {
                        hasSkill = true;
                        break;
                    }
                }

                if (!hasSkill) {
                    continue;
                }
            }

            List<String> teachesSkills =
                    new ArrayList<>();

            List<String> learnsSkills =
                    new ArrayList<>();

            for (UserSkill userSkill : userSkills) {

                if (userSkill.getSkill() == null
                        || userSkill.getSkill().getName() == null
                        || userSkill.getType() == null) {
                    continue;
                }

                String skillName =
                        userSkill.getSkill().getName();

                if (userSkill.getType() == SkillType.TEACH) {

                    if (!teachesSkills.contains(skillName)) {
                        teachesSkills.add(skillName);
                    }

                } else if (userSkill.getType() == SkillType.LEARN) {

                    if (!learnsSkills.contains(skillName)) {
                        learnsSkills.add(skillName);
                    }
                }
            }

            nearbyUsers.add(
                    new NearbyUserResponse(
                            user.getId(),
                            user.getName(),
                            user.getHeadline(),
                            user.getCity(),
                            user.getState(),
                            user.getCountry(),
                            user.getLatitude(),
                            user.getLongitude(),
                            Math.round(
                                    distanceKm * 100.0
                            ) / 100.0,
                            teachesSkills,
                            learnsSkills
                    )
            );
        }

        nearbyUsers.sort(
                Comparator.comparingDouble(
                        NearbyUserResponse::getDistanceKm
                )
        );

        return nearbyUsers;
    }

    private User findUser(String email) {

        return userRepository.findByEmail(email.trim())
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"));
    }

    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found with id: " + id));
    }

    private void validateUserEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestException(
                    "User email is required");
        }
    }
}