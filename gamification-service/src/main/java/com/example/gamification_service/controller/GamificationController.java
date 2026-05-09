package com.example.gamification_service.controller;

import com.example.gamification_service.dto.AchievementResponse;
import com.example.gamification_service.dto.ProgressResponse;
import com.example.gamification_service.dto.XpAwardResponse;
import com.example.gamification_service.service.GamificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/api/gamification")
public class GamificationController {

    private final GamificationService gamificationService;

    public GamificationController(GamificationService gamificationService) {
        this.gamificationService = gamificationService;
    }

    @PostMapping("/xp/add")
    public ResponseEntity<XpAwardResponse> addXp(
            @RequestParam(required = false) String username,
            Authentication authentication,
            @RequestParam int xpToAdd
    ) {
        String effectiveUsername = resolveUsername(username, authentication);
        return ResponseEntity.ok(gamificationService.addXp(effectiveUsername, xpToAdd));
    }

    @GetMapping("/progress/{username}")
    public ResponseEntity<ProgressResponse> getProgress(@PathVariable String username, Authentication authentication) {
        String effectiveUsername = resolveUsername(username, authentication);
        return ResponseEntity.ok(gamificationService.getProgress(effectiveUsername));
    }

    @GetMapping("/achievements/{username}")
    public ResponseEntity<List<AchievementResponse>> getAchievements(@PathVariable String username, Authentication authentication) {
        String effectiveUsername = resolveUsername(username, authentication);
        return ResponseEntity.ok(gamificationService.getUnlockedAchievements(effectiveUsername));
    }

    private String resolveUsername(String requestedUsername, Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user is required.");
        }

        if (requestedUsername != null && !requestedUsername.isBlank()
            && hasAnyRole(authentication.getAuthorities(), "ROLE_ADMIN")) {
            return requestedUsername.trim();
        }

        if (requestedUsername == null || requestedUsername.isBlank()) {
            return authentication.getName();
        }

        if (!requestedUsername.equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden to access another user's gamification data.");
        }

        return requestedUsername;
    }

    private boolean hasAnyRole(Collection<? extends GrantedAuthority> authorities, String... roles) {
        if (authorities == null) {
            return false;
        }

        for (GrantedAuthority authority : authorities) {
            for (String role : roles) {
                if (role.equals(authority.getAuthority())) {
                    return true;
                }
            }
        }

        return false;
    }
}
