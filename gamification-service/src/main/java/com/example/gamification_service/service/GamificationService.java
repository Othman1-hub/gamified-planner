package com.example.gamification_service.service;

import com.example.gamification_service.client.NotificationServiceClient;
import com.example.gamification_service.client.dto.TemplateNotificationRequest;
import com.example.gamification_service.dto.AchievementResponse;
import com.example.gamification_service.dto.ProgressResponse;
import com.example.gamification_service.dto.XpAwardResponse;
import com.example.gamification_service.model.AchievementDefinition;
import com.example.gamification_service.model.UserAchievement;
import com.example.gamification_service.model.UserProgress;
import com.example.gamification_service.repository.AchievementDefinitionRepository;
import com.example.gamification_service.repository.UserAchievementRepository;
import com.example.gamification_service.repository.UserProgressRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class GamificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GamificationService.class);
    private static final int XP_PER_LEVEL = 500;

    private final UserProgressRepository userProgressRepository;
    private final AchievementDefinitionRepository achievementDefinitionRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final NotificationServiceClient notificationServiceClient;

    public GamificationService(
            UserProgressRepository userProgressRepository,
            AchievementDefinitionRepository achievementDefinitionRepository,
            UserAchievementRepository userAchievementRepository,
            NotificationServiceClient notificationServiceClient
    ) {
        this.userProgressRepository = userProgressRepository;
        this.achievementDefinitionRepository = achievementDefinitionRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.notificationServiceClient = notificationServiceClient;
    }

    public XpAwardResponse addXp(String username, int xpToAdd) {
        validateUsername(username);
        if (xpToAdd <= 0) {
            throw new IllegalArgumentException("xpToAdd must be greater than zero.");
        }

        UserProgress progress = userProgressRepository.findByUsername(username)
                .orElseGet(() -> userProgressRepository.save(createNewProgress(username)));

        int previousLevel = progress.getLevel();
        progress.setTotalXp(progress.getTotalXp() + xpToAdd);
        progress.setLevel(calculateLevel(progress.getTotalXp()));
        progress = userProgressRepository.save(progress);

        boolean leveledUp = progress.getLevel() > previousLevel;
        List<AchievementResponse> newlyUnlocked = unlockEligibleAchievements(username, progress.getTotalXp());
        if (leveledUp) {
            sendLevelUpNotification(username, progress.getLevel());
        }

        String message = leveledUp
                ? "XP added. Level up to " + progress.getLevel() + "!"
                : "XP added successfully.";

        return new XpAwardResponse(message, toProgressResponse(progress), newlyUnlocked);
    }

    public ProgressResponse getProgress(String username) {
        validateUsername(username);

        UserProgress progress = userProgressRepository.findByUsername(username)
                .orElseGet(() -> userProgressRepository.save(createNewProgress(username)));

        return toProgressResponse(progress);
    }

    @Transactional(readOnly = true)
    public List<AchievementResponse> getUnlockedAchievements(String username) {
        validateUsername(username);

        return userAchievementRepository.findByUsernameOrderByUnlockedAtDesc(username)
                .stream()
                .map(this::toAchievementResponse)
                .toList();
    }

    private List<AchievementResponse> unlockEligibleAchievements(String username, int totalXp) {
        List<AchievementDefinition> eligibleDefinitions = achievementDefinitionRepository
                .findAllByOrderByXpThresholdAsc()
                .stream()
                .filter(definition -> totalXp >= definition.getXpThreshold())
                .toList();

        List<AchievementResponse> newlyUnlocked = new ArrayList<>();

        for (AchievementDefinition definition : eligibleDefinitions) {
            boolean alreadyUnlocked = userAchievementRepository
                    .existsByUsernameAndAchievement_Code(username, definition.getCode());

            if (alreadyUnlocked) {
                continue;
            }

            UserAchievement unlocked = new UserAchievement();
            unlocked.setUsername(username);
            unlocked.setAchievement(definition);

            UserAchievement saved = userAchievementRepository.save(unlocked);
            newlyUnlocked.add(toAchievementResponse(saved));
        }

        return newlyUnlocked;
    }

    private int calculateLevel(int totalXp) {
        return (totalXp / XP_PER_LEVEL) + 1;
    }

    private UserProgress createNewProgress(String username) {
        UserProgress progress = new UserProgress();
        progress.setUsername(username);
        progress.setTotalXp(0);
        progress.setLevel(1);
        return progress;
    }

    private ProgressResponse toProgressResponse(UserProgress progress) {
        return new ProgressResponse(progress.getUsername(), progress.getTotalXp(), progress.getLevel());
    }

    private AchievementResponse toAchievementResponse(UserAchievement unlocked) {
        AchievementDefinition achievement = unlocked.getAchievement();

        return new AchievementResponse(
                achievement.getCode(),
                achievement.getTitle(),
                achievement.getDescription(),
                achievement.getXpThreshold(),
                unlocked.getUnlockedAt()
        );
    }

    private void validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username is required.");
        }
    }

    private void sendLevelUpNotification(String username, int level) {
        TemplateNotificationRequest request = new TemplateNotificationRequest();
        request.setUsername(username);
        request.setChannel("IN_APP");
        request.setEventType("LEVEL_UP");
        request.setData(Map.of("level", String.valueOf(level)));

        try {
            notificationServiceClient.sendTemplateNotification(request);
        } catch (RuntimeException ex) {
            LOGGER.warn("Level-up notification failed for username={} level={}: {}", username, level, ex.getMessage());
        }
    }
}
