package com.example.task_service.client;

import com.example.task_service.client.dto.GamificationAwardResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "GAMIFICATION-SERVICE")
public interface GamificationServiceClient {

    @PostMapping("/api/gamification/xp/add")
    GamificationAwardResponse addXp(@RequestParam("username") String username, @RequestParam("xpToAdd") int xpToAdd);
}
