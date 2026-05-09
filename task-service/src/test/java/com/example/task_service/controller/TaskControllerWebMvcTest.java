package com.example.task_service.controller;

import com.example.task_service.client.GamificationServiceClient;
import com.example.task_service.client.NotificationServiceClient;
import com.example.task_service.client.dto.GamificationAwardResponse;
import com.example.task_service.client.dto.TemplateNotificationRequest;
import com.example.task_service.config.JwtAuthenticationFilter;
import com.example.task_service.config.SecurityConfig;
import com.example.task_service.config.JwtService;
import com.example.task_service.entity.Project;
import com.example.task_service.entity.Task;
import com.example.task_service.repository.ProjectRepository;
import com.example.task_service.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class TaskControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskRepository taskRepository;

    @MockitoBean
    private ProjectRepository projectRepository;

    @MockitoBean
    private GamificationServiceClient gamificationServiceClient;

    @MockitoBean
    private NotificationServiceClient notificationServiceClient;

        @MockitoBean
        private JwtService jwtService;

    @Test
        @WithMockUser(username = "alice", roles = "PROJECT_USER")
    void completeQuestAwardsXpThroughGamificationService() throws Exception {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Daily Standup");
        task.setXpReward(150);
        task.setCompleted(false);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        GamificationAwardResponse awardResponse = new GamificationAwardResponse();
        awardResponse.setMessage("XP added successfully.");
        when(gamificationServiceClient.addXp("alice", 150)).thenReturn(awardResponse);

        mockMvc.perform(post("/api/tasks/1/complete").param("username", "alice"))
                .andExpect(status().isOk())
                .andExpect(content().string("XP added successfully."));

        verify(taskRepository).save(task);
        verify(gamificationServiceClient).addXp("alice", 150);
        ArgumentCaptor<TemplateNotificationRequest> notificationCaptor = ArgumentCaptor.forClass(TemplateNotificationRequest.class);
        verify(notificationServiceClient).sendTemplateNotification(notificationCaptor.capture());
        assertThat(notificationCaptor.getValue().getUsername()).isEqualTo("alice");
        assertThat(notificationCaptor.getValue().getChannel()).isEqualTo("IN_APP");
        assertThat(notificationCaptor.getValue().getEventType()).isEqualTo("QUEST_COMPLETED");
        assertThat(notificationCaptor.getValue().getData().get("questTitle")).isEqualTo("Daily Standup");
        assertThat(notificationCaptor.getValue().getData().get("xpReward")).isEqualTo("150");
        assertThat(notificationCaptor.getValue().getData().get("resultMessage")).contains("XP added successfully.");
        assertThat(task.isCompleted()).isTrue();
    }

    @Test
        @WithMockUser(username = "bob", roles = "PROJECT_USER")
    void completeQuestReturnsFallbackMessageWhenGamificationServiceFails() throws Exception {
        Task task = new Task();
        task.setId(2L);
        task.setTitle("Bug Bash");
        task.setXpReward(200);
        task.setCompleted(false);

        when(taskRepository.findById(2L)).thenReturn(Optional.of(task));
        doThrow(new RuntimeException("service unavailable"))
                .when(gamificationServiceClient)
                .addXp("bob", 200);

        mockMvc.perform(post("/api/tasks/2/complete").param("username", "bob"))
                .andExpect(status().isOk())
                .andExpect(content().string("Quest completed, but XP could not be awarded right now."));

        verify(taskRepository).save(task);
        verify(gamificationServiceClient).addXp("bob", 200);
        verify(notificationServiceClient).sendTemplateNotification(any(TemplateNotificationRequest.class));
        assertThat(task.isCompleted()).isTrue();
    }

    @Test
        @WithMockUser(username = "carol", roles = "PROJECT_USER")
    void completeQuestStillReturnsXpMessageWhenNotificationServiceFails() throws Exception {
        Task task = new Task();
        task.setId(3L);
        task.setTitle("Release Checklist");
        task.setXpReward(80);
        task.setCompleted(false);

        when(taskRepository.findById(3L)).thenReturn(Optional.of(task));
        GamificationAwardResponse awardResponse = new GamificationAwardResponse();
        awardResponse.setMessage("XP added successfully.");
        when(gamificationServiceClient.addXp("carol", 80)).thenReturn(awardResponse);
        doThrow(new RuntimeException("notification unavailable"))
                .when(notificationServiceClient)
                .sendTemplateNotification(any(TemplateNotificationRequest.class));

        mockMvc.perform(post("/api/tasks/3/complete").param("username", "carol"))
                .andExpect(status().isOk())
                .andExpect(content().string("XP added successfully."));

        verify(taskRepository).save(task);
        verify(gamificationServiceClient).addXp("carol", 80);
        verify(notificationServiceClient).sendTemplateNotification(any(TemplateNotificationRequest.class));
        assertThat(task.isCompleted()).isTrue();
    }

        @Test
        @WithMockUser(username = "dave", roles = "GUEST")
        void createQuestIsForbiddenForUnknownRole() throws Exception {
                mockMvc.perform(post("/api/tasks/project/99")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("{\"title\":\"Blocked\",\"xpReward\":10}"))
                                .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(username = "projectUser1", roles = "PROJECT_USER")
        void createQuestAllowedForProjectUserRole() throws Exception {
                Project project = new Project();
                project.setId(5L);
                when(projectRepository.findById(5L)).thenReturn(Optional.of(project));

                when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
                        Task saved = invocation.getArgument(0);
                        saved.setId(11L);
                        return saved;
                });

                mockMvc.perform(post("/api/tasks/project/5")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"title\":\"Project User Quest\",\"xpReward\":45}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(11))
                        .andExpect(jsonPath("$.title").value("Project User Quest"))
                                .andExpect(jsonPath("$.xpReward").value(45));
        }
}
