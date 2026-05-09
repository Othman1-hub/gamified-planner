package com.example.notification_service.dto;

public class NotificationPreferenceResponse {

    private String username;
    private boolean emailEnabled;
    private boolean inAppEnabled;
    private boolean pushEnabled;

    public NotificationPreferenceResponse() {
    }

    public NotificationPreferenceResponse(String username, boolean emailEnabled, boolean inAppEnabled, boolean pushEnabled) {
        this.username = username;
        this.emailEnabled = emailEnabled;
        this.inAppEnabled = inAppEnabled;
        this.pushEnabled = pushEnabled;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isEmailEnabled() {
        return emailEnabled;
    }

    public void setEmailEnabled(boolean emailEnabled) {
        this.emailEnabled = emailEnabled;
    }

    public boolean isInAppEnabled() {
        return inAppEnabled;
    }

    public void setInAppEnabled(boolean inAppEnabled) {
        this.inAppEnabled = inAppEnabled;
    }

    public boolean isPushEnabled() {
        return pushEnabled;
    }

    public void setPushEnabled(boolean pushEnabled) {
        this.pushEnabled = pushEnabled;
    }
}
