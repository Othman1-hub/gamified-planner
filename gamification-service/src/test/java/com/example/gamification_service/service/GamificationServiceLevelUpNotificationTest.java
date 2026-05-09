package com.example.gamification_service.service;

import com.example.gamification_service.client.NotificationServiceClient;
import com.example.gamification_service.client.dto.TemplateNotificationRequest;
import com.example.gamification_service.dto.XpAwardResponse;
import com.example.gamification_service.model.UserProgress;
import com.example.gamification_service.repository.AchievementDefinitionRepository;
import com.example.gamification_service.repository.UserAchievementRepository;
import com.example.gamification_service.repository.UserProgressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GamificationServiceLevelUpNotificationTest {

    @Mock
    private UserProgressRepository userProgressRepository;

    @Mock
    private AchievementDefinitionRepository achievementDefinitionRepository;

    @Mock
    private UserAchievementRepository userAchievementRepository;

    @Mock
    private NotificationServiceClient notificationServiceClient;

    private GamificationService gamificationService;

    @BeforeEach
    void setUp() {
        gamificationService = new GamificationService(
                userProgressRepository,
                achievementDefinitionRepository,
                userAchievementRepository,
                notificationServiceClient
        );
    }

    @Test
    void addXpSendsLevelUpNotificationWhenLevelIncreases() {
        UserProgress progress = new UserProgress();
        progress.setUsername("alice");
        progress.setTotalXp(450);
        progress.setLevel(1);

        when(userProgressRepository.findByUsername("alice")).thenReturn(Optional.of(progress));
        when(userProgressRepository.save(any(UserProgress.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(achievementDefinitionRepository.findAllByOrderByXpThresholdAsc()).thenReturn(List.of());

        XpAwardResponse response = gamificationService.addXp("alice", 100);

        assertThat(response.getMessage()).isEqualTo("XP added. Level up to 2!");
        ArgumentCaptor<TemplateNotificationRequest> requestCaptor = ArgumentCaptor.forClass(TemplateNotificationRequest.class);
        verify(notificationServiceClient).sendTemplateNotification(requestCaptor.capture());
        assertThat(requestCaptor.getValue().getUsername()).isEqualTo("alice");
        assertThat(requestCaptor.getValue().getChannel()).isEqualTo("IN_APP");
        assertThat(requestCaptor.getValue().getEventType()).isEqualTo("LEVEL_UP");
        assertThat(requestCaptor.getValue().getData().get("level")).isEqualTo("2");
    }

    @Test
    void addXpDoesNotSendLevelUpNotificationWhenLevelUnchanged() {
        UserProgress progress = new UserProgress();
        progress.setUsername("bob");
        progress.setTotalXp(100);
        progress.setLevel(1);

        when(userProgressRepository.findByUsername("bob")).thenReturn(Optional.of(progress));
        when(userProgressRepository.save(any(UserProgress.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(achievementDefinitionRepository.findAllByOrderByXpThresholdAsc()).thenReturn(List.of());

        XpAwardResponse response = gamificationService.addXp("bob", 50);

        assertThat(response.getMessage()).isEqualTo("XP added successfully.");
        verify(notificationServiceClient, never()).sendTemplateNotification(any(TemplateNotificationRequest.class));
    }
}
