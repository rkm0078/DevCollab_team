
package com.devcollab.team.task;

import com.devcollab.team.project.MemberRepository;
import com.devcollab.team.project.ProjectRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            MemberRepository memberRepository
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Task createTask(
            Long projectId,
            Long userId,
            String title,
            TaskPriority priority,
            LocalDate dueDate
    ) {

        // Validate project ID
        if (projectId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project ID is required"
            );
        }

        // Validate authenticated user
        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        // Validate task title
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title is required"
            );
        }

        String normalizedTitle = title.trim();

        if (normalizedTitle.length() > 200) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title cannot exceed 200 characters"
            );
        }

        // Check whether project exists
        if (!projectRepository.existsById(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project not found"
            );
        }

        // Verify project membership
        if (memberRepository
                .findByIdProjectIdAndIdUserId(projectId, userId)
                .isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a member of this project"
            );
        }

        // Create and save task
        Task task = new Task(
                projectId,
                normalizedTitle,
                priority,
                dueDate
        );

        return taskRepository.save(task);
    }
}
