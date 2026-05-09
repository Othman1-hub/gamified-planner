package com.example.notification_service.service;

import com.example.notification_service.dto.NotificationHistoryItem;
import com.example.notification_service.dto.NotificationPreferenceResponse;
import com.example.notification_service.dto.NotificationResponse;
import com.example.notification_service.dto.SendNotificationRequest;
import com.example.notification_service.dto.SendTemplateNotificationRequest;
import com.example.notification_service.dto.UpdateNotificationPreferenceRequest;
import com.example.notification_service.model.NotificationEvent;
import com.example.notification_service.model.NotificationPreference;
import com.example.notification_service.repository.NotificationEventRepository;
import com.example.notification_service.repository.NotificationPreferenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional
public class NotificationService {

    private static final List<String> ALLOWED_CHANNELS = List.of("EMAIL", "IN_APP", "PUSH");
    private static final List<String> ALLOWED_EVENT_TYPES = List.of("QUEST_COMPLETED", "LEVEL_UP");

    private final NotificationPreferenceRepository preferenceRepository;
    private final NotificationEventRepository eventRepository;

    public NotificationService(NotificationPreferenceRepository preferenceRepository, NotificationEventRepository eventRepository) {
        this.preferenceRepository = preferenceRepository;
        this.eventRepository = eventRepository;
    }

    public NotificationResponse sendNotification(SendNotificationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request is required.");
        }

        String username = normalizeUsername(request.getUsername());
        String channel = normalizeChannel(request.getChannel());
        String subject = normalizeText(request.getSubject(), "subject");
        String message = normalizeText(request.getMessage(), "message");

        NotificationPreference preference = getOrCreatePreference(username);
        boolean enabled = isChannelEnabled(preference, channel);

        NotificationEvent event = new NotificationEvent();
        event.setUsername(username);
        event.setChannel(channel);
        event.setSubject(subject);
        event.setMessage(message);
        event.setStatus(enabled ? "SENT" : "SKIPPED");
        event = eventRepository.save(event);

        String responseMessage = enabled
                ? "Notification accepted for delivery."
                : "Notification skipped because this channel is disabled by user preference.";

        return new NotificationResponse(event.getId(), event.getStatus(), responseMessage, enabled);
    }

    public NotificationResponse sendTemplateNotification(SendTemplateNotificationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request is required.");
        }

        String username = normalizeUsername(request.getUsername());
        String channel = normalizeChannel(request.getChannel());
        String eventType = normalizeEventType(request.getEventType());
        Map<String, String> data = request.getData() == null ? Map.of() : request.getData();

        SendNotificationRequest renderedRequest = renderTemplateNotification(username, channel, eventType, data);
        return sendNotification(renderedRequest);
    }

    public NotificationPreferenceResponse getPreferences(String username) {
        NotificationPreference preference = getOrCreatePreference(normalizeUsername(username));
        return toPreferenceResponse(preference);
    }

    public NotificationPreferenceResponse updatePreferences(String username, UpdateNotificationPreferenceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request is required.");
        }

        NotificationPreference preference = getOrCreatePreference(normalizeUsername(username));
        preference.setEmailEnabled(request.isEmailEnabled());
        preference.setInAppEnabled(request.isInAppEnabled());
        preference.setPushEnabled(request.isPushEnabled());

        return toPreferenceResponse(preferenceRepository.save(preference));
    }

    @Transactional(readOnly = true)
    public List<NotificationHistoryItem> getRecentHistory(String username) {
        String normalizedUsername = normalizeUsername(username);

        return eventRepository.findTop20ByUsernameOrderByCreatedAtDesc(normalizedUsername)
                .stream()
                .map(event -> new NotificationHistoryItem(
                        event.getId(),
                        event.getChannel(),
                        event.getStatus(),
                        event.getSubject(),
                        event.getMessage(),
                        event.getCreatedAt()
                ))
                .toList();
    }

    private NotificationPreference getOrCreatePreference(String username) {
        return preferenceRepository.findByUsername(username)
                .orElseGet(() -> {
                    NotificationPreference preference = new NotificationPreference();
                    preference.setUsername(username);
                    preference.setEmailEnabled(true);
                    preference.setInAppEnabled(true);
                    preference.setPushEnabled(false);
                    return preferenceRepository.save(preference);
                });
    }

    private NotificationPreferenceResponse toPreferenceResponse(NotificationPreference preference) {
        return new NotificationPreferenceResponse(
                preference.getUsername(),
                preference.isEmailEnabled(),
                preference.isInAppEnabled(),
                preference.isPushEnabled()
        );
    }

    private SendNotificationRequest renderTemplateNotification(
            String username,
            String channel,
            String eventType,
            Map<String, String> data
    ) {
        String subject;
        String message;

        switch (eventType) {
            case "QUEST_COMPLETED" -> {
                String questTitle = requireTemplateValue(data, "questTitle");
                String xpReward = requireTemplateValue(data, "xpReward");
                String resultMessage = data.getOrDefault("resultMessage", "").trim();

                subject = "Quest completed: " + questTitle;
                message = "You completed \"" + questTitle + "\" for " + xpReward + " XP.";
                if (!resultMessage.isBlank()) {
                    message = message + " " + resultMessage;
                }
            }
            case "LEVEL_UP" -> {
                String level = requireTemplateValue(data, "level");

                subject = "Level up!";
                message = "You reached level " + level + ". Keep going!";
            }
            default -> throw new IllegalArgumentException("Unsupported eventType: " + eventType);
        }

        SendNotificationRequest request = new SendNotificationRequest();
        request.setUsername(username);
        request.setChannel(channel);
        request.setSubject(subject);
        request.setMessage(message);
        return request;
    }

    private boolean isChannelEnabled(NotificationPreference preference, String channel) {
        return switch (channel) {
            case "EMAIL" -> preference.isEmailEnabled();
            case "IN_APP" -> preference.isInAppEnabled();
            case "PUSH" -> preference.isPushEnabled();
            default -> false;
        };
    }

    private String normalizeChannel(String rawChannel) {
        if (rawChannel == null || rawChannel.isBlank()) {
            throw new IllegalArgumentException("channel is required.");
        }

        String normalized = rawChannel.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_CHANNELS.contains(normalized)) {
            throw new IllegalArgumentException("channel must be one of EMAIL, IN_APP, PUSH.");
        }

        return normalized;
    }

    private String normalizeEventType(String rawEventType) {
        if (rawEventType == null || rawEventType.isBlank()) {
            throw new IllegalArgumentException("eventType is required.");
        }

        String normalized = rawEventType.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_EVENT_TYPES.contains(normalized)) {
            throw new IllegalArgumentException("eventType must be one of QUEST_COMPLETED, LEVEL_UP.");
        }

        return normalized;
    }

    private String normalizeUsername(String rawUsername) {
        if (rawUsername == null || rawUsername.isBlank()) {
            throw new IllegalArgumentException("username is required.");
        }

        return rawUsername.trim();
    }

    private String normalizeText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private String requireTemplateValue(Map<String, String> data, String key) {
        String value = data.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("template data key is required: " + key);
        }

        return value.trim();
    }
}
