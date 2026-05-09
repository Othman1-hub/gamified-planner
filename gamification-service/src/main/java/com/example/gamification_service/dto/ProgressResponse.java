package com.example.gamification_service.dto;

public class ProgressResponse {

    private String username;
    private int totalXp;
    private int level;

    public ProgressResponse() {
    }

    public ProgressResponse(String username, int totalXp, int level) {
        this.username = username;
        this.totalXp = totalXp;
        this.level = level;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getTotalXp() {
        return totalXp;
    }

    public void setTotalXp(int totalXp) {
        this.totalXp = totalXp;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
}
