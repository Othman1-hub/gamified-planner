package com.example.gamification_service.client;

import com.example.gamification_service.client.dto.NotificationDeliveryResponse;
import com.example.gamification_service.client.dto.TemplateNotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "NOTIFICATION-SERVICE")
public interface NotificationServiceClient {

    @PostMapping("/api/notifications/send-template")
    NotificationDeliveryResponse sendTemplateNotification(@RequestBody TemplateNotificationRequest request);
}
