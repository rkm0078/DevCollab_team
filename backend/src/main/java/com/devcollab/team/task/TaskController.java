package com.devcollab.team.task;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<Task> createTask(
            @PathVariable Long projectId,
            @RequestBody TaskCreateRequest request,
            Authentication authentication
    ) {
        Long userId;

        try {
            userId = Long.parseLong(authentication.getName());
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        Task createdTask = taskService.createTask(
                projectId,
                userId,
                request.title(),
                request.priority(),
                request.dueDate()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdTask);
    }
}
