package com.example.task_service.controller;

import com.example.task_service.entity.Project;
import com.example.task_service.repository.ProjectRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectRepository projectRepository;

    public ProjectController(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @PostMapping
    public Project createProject(@RequestBody Project project, Authentication authentication) {
        String effectiveUserId = resolveRequestedUserId(project.getUserId(), authentication);
        project.setUserId(effectiveUserId);
        return projectRepository.save(project);
    }

    @GetMapping("/player/{userId}")
    public List<Project> getPlayerProjects(@PathVariable String userId, Authentication authentication) {
        String effectiveUserId = resolveRequestedUserId(userId, authentication);
        return projectRepository.findByUserId(effectiveUserId);
    }

    private String resolveRequestedUserId(String requestedUserId, Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new RuntimeException("Authenticated user is required.");
        }

        if (requestedUserId != null && !requestedUserId.isBlank()
                && hasAnyRole(authentication.getAuthorities(), "ROLE_ADMIN")) {
            return requestedUserId.trim();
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
}