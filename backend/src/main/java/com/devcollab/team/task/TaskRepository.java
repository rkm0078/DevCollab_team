package com.devcollab.team.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Find a task only if it belongs to the specified project
    Optional<Task> findByIdAndProjectId(Long id, Long projectId);

    // Retrieve all tasks belonging to a project
    List<Task> findAllByProjectIdOrderByIdAsc(Long projectId);

    // Retrieve tasks assigned to a particular user within a project
    List<Task> findAllByProjectIdAndAssigneeIdOrderByIdAsc(
            Long projectId,
            Long assigneeId
    );

    // Delete a task within a specific project
    void deleteByIdAndProjectId(Long id, Long projectId);
}
