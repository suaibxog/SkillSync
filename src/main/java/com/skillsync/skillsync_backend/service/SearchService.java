package com.skillsync.skillsync_backend.service;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.dto.PageResponse;
import com.skillsync.skillsync_backend.dto.SearchUserResponse;
import com.skillsync.skillsync_backend.entity.SkillType;
import com.skillsync.skillsync_backend.entity.User;
import com.skillsync.skillsync_backend.entity.UserSkill;
import com.skillsync.skillsync_backend.repository.UserRepository;
import com.skillsync.skillsync_backend.repository.UserSkillRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SearchService {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;

    public SearchService(
            UserRepository userRepository,
            UserSkillRepository userSkillRepository) {

        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
    }

    public PageResponse<SearchUserResponse> searchUsers(
            String query,
            String currentUserEmail,
            int page,
            int size) {

        validatePagination(page, size);

        if (query == null || query.trim().isEmpty()) {
            throw new BadRequestException("Search query is required");
        }

        String searchQuery = query.trim();

        Pageable pageable = PageRequest.of(page, size);

        Page<User> users =
                userRepository
                        .findByNameContainingIgnoreCaseOrHeadlineContainingIgnoreCase(
                                searchQuery,
                                searchQuery,
                                pageable
                        );

        List<SearchUserResponse> content =
                users.getContent().stream()
                        .filter(user ->
                                !user.getEmail()
                                        .equalsIgnoreCase(currentUserEmail))
                        .map(this::toResponse)
                        .toList();

        return new PageResponse<>(
                content,
                users.getNumber(),
                users.getSize(),
                users.getTotalElements(),
                users.getTotalPages(),
                users.isFirst(),
                users.isLast()
        );
    }

    public PageResponse<SearchUserResponse> searchBySkill(
            String skill,
            String type,
            String currentUserEmail,
            int page,
            int size) {

        validatePagination(page, size);

        if (skill == null || skill.trim().isEmpty()) {
            throw new BadRequestException("Skill is required");
        }

        String skillQuery = skill.trim();

        Pageable pageable = PageRequest.of(page, size);

        Page<UserSkill> userSkills;

        if (type == null || type.trim().isEmpty()) {

            userSkills =
                    userSkillRepository
                            .findBySkill_NameContainingIgnoreCase(
                                    skillQuery,
                                    pageable
                            );

        } else {

            SkillType skillType;

            try {
                skillType = SkillType.valueOf(
                        type.trim().toUpperCase()
                );
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException(
                        "Type must be TEACH or LEARN"
                );
            }

            userSkills =
                    userSkillRepository
                            .findBySkill_NameContainingIgnoreCaseAndType(
                                    skillQuery,
                                    skillType,
                                    pageable
                            );
        }

        Set<Long> addedUserIds = new LinkedHashSet<>();

        List<SearchUserResponse> content =
                userSkills.getContent().stream()
                        .map(UserSkill::getUser)
                        .filter(user ->
                                !user.getEmail()
                                        .equalsIgnoreCase(currentUserEmail))
                        .filter(user ->
                                addedUserIds.add(user.getId()))
                        .map(this::toResponse)
                        .toList();

        return new PageResponse<>(
                content,
                userSkills.getNumber(),
                userSkills.getSize(),
                userSkills.getTotalElements(),
                userSkills.getTotalPages(),
                userSkills.isFirst(),
                userSkills.isLast()
        );
    }

    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new BadRequestException(
                    "Page must be 0 or greater"
            );
        }

        if (size <= 0 || size > 50) {
            throw new BadRequestException(
                    "Size must be between 1 and 50"
            );
        }
    }

    private SearchUserResponse toResponse(User user) {

        return new SearchUserResponse(
                user.getId(),
                user.getName(),
                user.getHeadline(),
                user.getCity(),
                user.getState(),
                user.getCountry()
        );
    }
}