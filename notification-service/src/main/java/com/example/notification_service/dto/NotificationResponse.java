package com.example.notification_service.dto;

public class NotificationResponse {

    private Long notificationId;
    private String status;
    private String message;
    private boolean delivered;

    public NotificationResponse() {
    }

    public NotificationResponse(Long notificationId, String status, String message, boolean delivered) {
        this.notificationId = notificationId;
        this.status = status;
        this.message = message;
        this.delivered = delivered;
    }

    public Long getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isDelivered() {
        return delivered;
    }

    public void setDelivered(boolean delivered) {
        this.delivered = delivered;
    }
}
