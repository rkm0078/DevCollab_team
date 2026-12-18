package com.devcollab.team.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectSummary create(@AuthenticationPrincipal Jwt principal,
                                 @Valid @RequestBody CreateProjectRequest request) {
        return projectService.createProject(request.name(), Long.valueOf(principal.getSubject()));
    }

    @GetMapping
    public List<ProjectSummary> list(@AuthenticationPrincipal Jwt principal) {
        return projectService.listProjectsForUser(Long.valueOf(principal.getSubject()));
    }

    public record CreateProjectRequest(@NotBlank @Size(max = 150) String name) {
    }
}
