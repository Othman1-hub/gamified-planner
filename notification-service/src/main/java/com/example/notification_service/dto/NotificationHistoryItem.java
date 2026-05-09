package com.example.notification_service.dto;

import java.time.LocalDateTime;

public class NotificationHistoryItem {

    private Long id;
    private String channel;
    private String status;
    private String subject;
    private String message;
    private LocalDateTime createdAt;

    public NotificationHistoryItem() {
    }

    public NotificationHistoryItem(Long id, String channel, String status, String subject, String message, LocalDateTime createdAt) {
        this.id = id;
        this.channel = channel;
        this.status = status;
        this.subject = subject;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
