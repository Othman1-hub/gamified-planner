package com.example.gamification_service.repository;

import com.example.gamification_service.model.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {

    List<UserAchievement> findByUsernameOrderByUnlockedAtDesc(String username);

    boolean existsByUsernameAndAchievement_Code(String username, String code);
}
