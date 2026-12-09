package com.devcollab.team.project;


// It is mapped to the "project_members" table in the database.
import jakarta.persistence.Column;  
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "project_members")
public class Member {

    @EmbeddedId  // Composite primary key consisting of project ID and user ID.
    private MemberId id;  // Composite primary key consisting of project ID and user ID.

    @ManyToOne(fetch = FetchType.LAZY, optional = false)  // Many-to-one relationship with the Project entity, fetched lazily and cannot be null.
    @MapsId("projectId")  // Maps the projectId attribute of the embedded ID to the associated Project entity.
    @JoinColumn(name = "project_id", nullable = false)  // Specifies the foreign key column for the project relationship, which cannot be null.
    private Project project;  // The associated Project entity for this membership.

    @Column(nullable = false, length = 20)  // Specifies that the role column cannot be null and has a maximum length of 20 characters.
    private String role;  // The role of the member within the project (e.g., "admin", "member").

    protected Member() {  // Default constructor required by JPA. It is protected to prevent direct instantiation outside of the JPA context.
    }

    public Member(Project project, Long userId, String role) {
        this.project = project;
        this.id = new MemberId(project.getId(), userId);
        this.role = role;
    }

    public MemberId getId() { return id; }  // Getter for the composite primary key (MemberId) of this membership.

    public Project getProject() { return project; }  // Getter for the associated Project entity of this membership.

    public String getRole() { return role; }  // Getter for the role of the member within the project.
}
