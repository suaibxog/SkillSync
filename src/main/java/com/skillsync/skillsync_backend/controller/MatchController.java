package com.skillsync.skillsync_backend.controller;
import com.skillsync.skillsync_backend.exception.UnauthorizedException;
import com.skillsync.skillsync_backend.dto.MatchResponse;
import com.skillsync.skillsync_backend.service.MatchService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping("/{userId}")
    public List<MatchResponse> getMatches(
            @PathVariable Long userId,
            Authentication authentication) {

        Long loggedInUserId = matchService.getUserIdByEmail(
                authentication.getName()
        );

        if (!loggedInUserId.equals(userId)) {
            throw new UnauthorizedException(
                    "You can only view your own matches"
            );
        }


        return matchService.findMatches(userId);
    }
}