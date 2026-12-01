package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.NearbyUserResponse;
import com.skillsync.skillsync_backend.dto.PageResponse;
import com.skillsync.skillsync_backend.dto.SearchUserResponse;
import com.skillsync.skillsync_backend.service.SearchService;
import com.skillsync.skillsync_backend.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;
    private final UserService userService;

    public SearchController(
            SearchService searchService,
            UserService userService) {

        this.searchService = searchService;
        this.userService = userService;
    }

    @GetMapping("/users")
    public PageResponse<SearchUserResponse> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        return searchService.searchUsers(
                query,
                authentication.getName(),
                page,
                size
        );
    }

    @GetMapping("/skills")
    public PageResponse<SearchUserResponse> searchBySkill(
            @RequestParam String skill,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        return searchService.searchBySkill(
                skill,
                type,
                authentication.getName(),
                page,
                size
        );
    }

    @GetMapping("/nearby")
    public List<NearbyUserResponse> searchNearby(
            @RequestParam(defaultValue = "10") double radiusKm,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String type,
            Authentication authentication) {

        return userService.getNearbyUsers(
                authentication.getName(),
                radiusKm,
                skill,
                type
        );
    }
}