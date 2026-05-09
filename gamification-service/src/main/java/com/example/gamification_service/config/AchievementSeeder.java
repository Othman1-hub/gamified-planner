package com.example.gamification_service.config;

import com.example.gamification_service.model.AchievementDefinition;
import com.example.gamification_service.repository.AchievementDefinitionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AchievementSeeder {

    @Bean
    CommandLineRunner seedAchievements(AchievementDefinitionRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            repository.saveAll(List.of(
                    new AchievementDefinition("FIRST_100", "First Steps", "Earn your first 100 XP", 100),
                    new AchievementDefinition("RISING_STAR", "Rising Star", "Reach 500 XP", 500),
                    new AchievementDefinition("HIGH_FLYER", "High Flyer", "Reach 1000 XP", 1000),
                    new AchievementDefinition("LEGEND", "Legend", "Reach 2500 XP", 2500)
            ));
        };
    }
}
