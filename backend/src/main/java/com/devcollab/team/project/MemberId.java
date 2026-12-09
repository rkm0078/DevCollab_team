package com.devcollab.team.project;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable  // This annotation indicates that this class is a composite primary key that can be embedded in an entity. It is used to define a composite key for the Member entity, consisting of projectId and userId.
public class MemberId implements Serializable {  // This class represents the composite primary key for the Member entity, consisting of projectId and userId.

    @Column(name = "project_id")  // Specifies the column name in the database for the projectId field.
    private Long projectId;  // The ID of the project associated with this membership.

    @Column(name = "user_id")  // Specifies the column name in the database for the userId field.
    private Long userId;  // The ID of the user associated with this membership.

    protected MemberId() { // Default constructor required by JPA. It is protected to prevent direct instantiation outside of the JPA context.
    }

    public MemberId(Long projectId, Long userId) {  // Constructor to create a new MemberId instance with the specified projectId and userId.
        this.projectId = projectId;  // Assign the provided projectId to the projectId field of this instance.
        this.userId = userId;  // Assign the provided userId to the userId field of this instance.
    }

    public Long getProjectId() { return projectId; }  // Getter for the projectId field of this MemberId instance. It returns the ID of the project associated with this membership.

    public Long getUserId() { return userId; }  // Getter for the userId field of this MemberId instance. It returns the ID of the user associated with this membership.

    @Override
    public boolean equals(Object other) {  // Override the equals method to compare two MemberId instances for equality based on their projectId and userId fields.
        if (this == other) return true;  // Check if the current instance is the same as the other object. If they are the same instance, return true.
        if (!(other instanceof MemberId that)) return false;  // Check if the other object is an instance of MemberId. If not, return false. If it is, cast it to MemberId and assign it to the variable 'that'.
        return Objects.equals(projectId, that.projectId)  // Check if the projectId fields of both instances are equal using Objects.equals to handle null values safely. If they are equal, continue to check the userId fields.
                && Objects.equals(userId, that.userId);  // Check if the userId fields of both instances are equal using Objects.equals to handle null values safely. If both projectId and userId fields are equal, return true; otherwise, return false.
    }

    @Override
    public int hashCode() { return Objects.hash(projectId, userId); }  // Override the hashCode method to generate a hash code for this MemberId instance based on its projectId and userId fields. This ensures that equal objects have the same hash code, which is important for using instances in hash-based collections like HashMap or HashSet.
}
