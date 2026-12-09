package com.devcollab.team.project;

import org.springframework.stereotype.Service;  // Import the @Service annotation from Spring Framework to indicate that this class is a service component in the application context.
import org.springframework.transaction.annotation.Transactional;  // Import the @Transactional annotation from Spring Framework to manage transactions for the methods in this service class.

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;

    public ProjectService(ProjectRepository projectRepository, MemberRepository memberRepository) {  // Constructor for the ProjectService class. It takes two parameters: a ProjectRepository and a MemberRepository. These repositories are used to interact with the database for project and membership-related operations.
        this.projectRepository = projectRepository;  // Assign the provided ProjectRepository instance to the projectRepository field of this service class.
        this.memberRepository = memberRepository;  
    }

    @Transactional
    public ProjectSummary createProject(String name, Long creatorId) {  // Create a new project with the specified name and associate it with the creator's user ID. This method is transactional, meaning that all database operations within it will be executed as a single unit of work.
        if (creatorId == null) {
            throw new IllegalArgumentException("creatorId is required");  // Check if the creatorId parameter is null. If it is, throw an IllegalArgumentException with a message indicating that the creatorId is required. This ensures that a valid user ID is provided when creating a project.
        }

        String validatedName = validateName(name);  // Validate the provided project name by calling the validateName method. This method checks if the name is not null, trims whitespace, and ensures that it meets the length requirements. If the name is invalid, an IllegalArgumentException will be thrown.
        Project project = projectRepository.save(new Project(validatedName));  // Create a new Project instance with the validated name and save it to the database using the projectRepository. The save method returns the persisted Project entity, which includes the generated ID.

        Member owner = memberRepository.save(new Member(project, creatorId, "OWNER"));  // Create a new Member instance representing the creator's membership in the project with the role of "OWNER". The Member constructor takes the project, creatorId, and role as parameters. The memberRepository.save method persists this membership to the database and returns the persisted Member entity.
        return toSummary(owner);  // Convert the persisted Member entity to a ProjectSummary DTO (Data Transfer Object) by calling the toSummary method. This method extracts relevant information from the Member and associated Project entities and returns a ProjectSummary object, which is then returned as the result of the createProject method.
    }

    @Transactional(readOnly = true)  // Mark the listProjectsForUser method as read-only transactional, indicating that it does not modify the database and can be optimized for read operations.
    public List<ProjectSummary> listProjectsForUser(Long userId) {  // List all projects associated with the specified user ID. This method retrieves the user's memberships and converts them to ProjectSummary DTOs for presentation. The read-only transaction ensures that no changes are made to the database during this operation.
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");  // Check if the userId parameter is null. If it is, throw an IllegalArgumentException with a message indicating that the userId is required. This ensures that a valid user ID is provided when listing projects for a user.
        }

        return memberRepository.findByUserId(userId).stream()  
                .map(this::toSummary)
                .toList();
    }

    private String validateName(String name) {  // Validate the provided project name to ensure it meets the required criteria. This method checks if the name is not null, trims whitespace, and ensures that it has a length between 1 and 150 characters. If the name is invalid, an IllegalArgumentException is thrown with an appropriate message.
        if (name == null) {
            throw new IllegalArgumentException("name is required");
        }

        String validatedName = name.trim();  // Trim leading and trailing whitespace from the provided name to ensure that the validation checks are performed on the actual content of the name, without any extra spaces.
        if (validatedName.isEmpty() || validatedName.length() > 150) {
            throw new IllegalArgumentException("name must contain 1 to 150 characters");
        }
        return validatedName;
    }

    private ProjectSummary toSummary(Member member) {  // Convert a Member entity to a ProjectSummary DTO.
        Project project = member.getProject();
        return new ProjectSummary(project.getId(), project.getName(), member.getRole());
    }
}
