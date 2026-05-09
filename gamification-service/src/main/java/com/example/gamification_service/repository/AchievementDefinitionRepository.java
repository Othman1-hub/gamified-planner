package com.example.gamification_service.repository;

import com.example.gamification_service.model.AchievementDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchievementDefinitionRepository extends JpaRepository<AchievementDefinition, Long> {

    List<AchievementDefinition> findAllByOrderByXpThresholdAsc();
}
