package com.example.gamification_service.dto;

import java.util.List;

public class XpAwardResponse {

    private String message;
    private ProgressResponse progress;
    private List<AchievementResponse> newlyUnlocked;

    public XpAwardResponse() {
    }

    public XpAwardResponse(String message, ProgressResponse progress, List<AchievementResponse> newlyUnlocked) {
        this.message = message;
        this.progress = progress;
        this.newlyUnlocked = newlyUnlocked;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ProgressResponse getProgress() {
        return progress;
    }

    public void setProgress(ProgressResponse progress) {
        this.progress = progress;
    }

    public List<AchievementResponse> getNewlyUnlocked() {
        return newlyUnlocked;
    }

    public void setNewlyUnlocked(List<AchievementResponse> newlyUnlocked) {
        this.newlyUnlocked = newlyUnlocked;
    }
}
