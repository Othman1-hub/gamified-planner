package com.example.task_service.repository;

import com.example.task_service.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Changed from findByUserId to findByProjectId
    List<Task> findByProjectId(Long projectId);
}