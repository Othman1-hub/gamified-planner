package com.example.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 1. Identity Service
                .route("identity-service", r -> r.path("/api/auth/**")
                        .uri("lb://IDENTITY-SERVICE"))

                // 1b. Identity Service (User Admin)
                .route("identity-service-users", r -> r.path("/api/users/**")
                        .uri("lb://IDENTITY-SERVICE"))
                
                // 2. Task Service (Quests)
                .route("task-service-tasks", r -> r.path("/api/tasks/**")
                        .uri("lb://TASK-SERVICE"))
                        
                // 3. Task Service (Projects) <-- THIS IS THE MISSING PIECE
                .route("task-service-projects", r -> r.path("/api/projects/**")
                        .uri("lb://TASK-SERVICE"))

                // 4. Gamification Service
                .route("gamification-service", r -> r.path("/api/gamification/**")
                        .uri("lb://GAMIFICATION-SERVICE"))

                // 5. Notification Service
                .route("notification-service", r -> r.path("/api/notifications/**")
                        .uri("lb://NOTIFICATION-SERVICE"))
                .build();
    }
}
