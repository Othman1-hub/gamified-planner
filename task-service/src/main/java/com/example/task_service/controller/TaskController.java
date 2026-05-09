package com.example.task_service.controller;

import com.example.task_service.client.GamificationServiceClient;
import com.example.task_service.client.NotificationServiceClient;
import com.example.task_service.client.dto.GamificationAwardResponse;
import com.example.task_service.client.dto.TemplateNotificationRequest;
import com.example.task_service.entity.Task;
import com.example.task_service.entity.Project;
import com.example.task_service.repository.TaskRepository;
import com.example.task_service.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskController.class);

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final GamificationServiceClient gamificationServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    public TaskController(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            GamificationServiceClient gamificationServiceClient,
            NotificationServiceClient notificationServiceClient
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.gamificationServiceClient = gamificationServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @PostMapping("/project/{projectId}")
    public Task createQuest(@PathVariable Long projectId, @RequestBody Task task) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found!"));
        
        task.setProject(project);
        return taskRepository.save(task);
    }
    @PostMapping("/{taskId}/complete")
    public String completeQuest(
            @PathVariable Long taskId,
            @RequestParam(required = false) String username,
            Authentication authentication
    ) {
        String effectiveUsername = resolveUsername(username, authentication);

        // 1. Find the task
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found!"));
        
        if (task.isCompleted()) {
            return "Quest is already completed!";
        }

        task.setCompleted(true);
        taskRepository.save(task);

        String completionResultMessage = "Quest completed and XP awarded.";

        try {
            GamificationAwardResponse response = gamificationServiceClient.addXp(effectiveUsername, task.getXpReward());
            if (response != null && response.getMessage() != null && !response.getMessage().isBlank()) {
                completionResultMessage = response.getMessage();
            }
        } catch (RuntimeException ex) {
            LOGGER.warn("Quest completed but XP award failed for username={} taskId={}: {}", effectiveUsername, taskId, ex.getMessage());
            completionResultMessage = "Quest completed, but XP could not be awarded right now.";
        }

        sendCompletionNotification(effectiveUsername, task, completionResultMessage, taskId);
        return completionResultMessage;
    }

    private String resolveUsername(String requestedUsername, Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new RuntimeException("Authenticated user is required.");
        }

        if (requestedUsername != null && !requestedUsername.isBlank()
            && hasAnyRole(authentication.getAuthorities(), "ROLE_ADMIN")) {
            return requestedUsername.trim();
        }

        return authentication.getName();
    }

    private boolean hasAnyRole(Collection<? extends GrantedAuthority> authorities, String... roles) {
        if (authorities == null) {
            return false;
        }

        for (GrantedAuthority authority : authorities) {
            for (String role : roles) {
                if (role.equals(authority.getAuthority())) {
                    return true;
                }
            }
        }

        return false;
    }

    private void sendCompletionNotification(String username, Task task, String completionResultMessage, Long taskId) {
        String questTitle = (task.getTitle() == null || task.getTitle().isBlank())
                ? "Quest #" + taskId
                : task.getTitle().trim();

        TemplateNotificationRequest request = new TemplateNotificationRequest();
        request.setUsername(username);
        request.setChannel("IN_APP");
        request.setEventType("QUEST_COMPLETED");
        request.setData(Map.of(
                "questTitle", questTitle,
                "xpReward", String.valueOf(task.getXpReward()),
                "resultMessage", completionResultMessage
        ));

        try {
            notificationServiceClient.sendTemplateNotification(request);
        } catch (RuntimeException ex) {
            LOGGER.warn("Quest completed but notification failed for username={} taskId={}: {}", username, taskId, ex.getMessage());
        }
    }
}