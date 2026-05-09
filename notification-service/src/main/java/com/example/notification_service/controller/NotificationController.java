package com.example.notification_service.controller;

import com.example.notification_service.dto.NotificationHistoryItem;
import com.example.notification_service.dto.NotificationPreferenceResponse;
import com.example.notification_service.dto.NotificationResponse;
import com.example.notification_service.dto.SendNotificationRequest;
import com.example.notification_service.dto.SendTemplateNotificationRequest;
import com.example.notification_service.dto.UpdateNotificationPreferenceRequest;
import com.example.notification_service.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(
            @RequestBody SendNotificationRequest request,
            Authentication authentication
    ) {
        request.setUsername(resolveUsername(request.getUsername(), authentication));
        return ResponseEntity.ok(notificationService.sendNotification(request));
    }

    @PostMapping("/send-template")
    public ResponseEntity<NotificationResponse> sendTemplateNotification(
            @RequestBody SendTemplateNotificationRequest request,
            Authentication authentication
    ) {
        request.setUsername(resolveUsername(request.getUsername(), authentication));
        return ResponseEntity.ok(notificationService.sendTemplateNotification(request));
    }

    @GetMapping("/preferences/{username}")
    public ResponseEntity<NotificationPreferenceResponse> getPreferences(
            @PathVariable String username,
            Authentication authentication
    ) {
        String effectiveUsername = resolveUsername(username, authentication);
        return ResponseEntity.ok(notificationService.getPreferences(effectiveUsername));
    }

    @PutMapping("/preferences/{username}")
    public ResponseEntity<NotificationPreferenceResponse> updatePreferences(
            @PathVariable String username,
            @RequestBody UpdateNotificationPreferenceRequest request,
            Authentication authentication
    ) {
        String effectiveUsername = resolveUsername(username, authentication);
        return ResponseEntity.ok(notificationService.updatePreferences(effectiveUsername, request));
    }

    @GetMapping("/history/{username}")
    public ResponseEntity<List<NotificationHistoryItem>> getHistory(
            @PathVariable String username,
            Authentication authentication
    ) {
        String effectiveUsername = resolveUsername(username, authentication);
        return ResponseEntity.ok(notificationService.getRecentHistory(effectiveUsername));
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
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden to access another user's notification data.");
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
