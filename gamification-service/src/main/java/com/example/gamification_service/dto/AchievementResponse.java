package com.example.gamification_service.dto;

import java.time.LocalDateTime;

public class AchievementResponse {

    private String code;
    private String title;
    private String description;
    private int xpThreshold;
    private LocalDateTime unlockedAt;

    public AchievementResponse() {
    }

    public AchievementResponse(String code, String title, String description, int xpThreshold, LocalDateTime unlockedAt) {
        this.code = code;
        this.title = title;
        this.description = description;
        this.xpThreshold = xpThreshold;
        this.unlockedAt = unlockedAt;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getXpThreshold() {
        return xpThreshold;
    }

    public void setXpThreshold(int xpThreshold) {
        this.xpThreshold = xpThreshold;
    }

    public LocalDateTime getUnlockedAt() {
        return unlockedAt;
    }

    public void setUnlockedAt(LocalDateTime unlockedAt) {
        this.unlockedAt = unlockedAt;
    }
}
