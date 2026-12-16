package com.devcollab.team.task;

import java.time.LocalDate;

public record TaskCreateRequest(
        String title,
        TaskPriority priority,
        LocalDate dueDate
) {
}