package com.example.notification_service.repository;

import com.example.notification_service.model.NotificationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationEventRepository extends JpaRepository<NotificationEvent, Long> {

    List<NotificationEvent> findTop20ByUsernameOrderByCreatedAtDesc(String username);
}
