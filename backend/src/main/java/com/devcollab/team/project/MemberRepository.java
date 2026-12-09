package com.devcollab.team.project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MemberRepository extends JpaRepository<Member, MemberId> {

    /**
     * Returns a user's memberships together with the associated project.
     * User IDs are Longs, matching users.id and the numeric authentication subject.
     */
    @Query("select m from Member m join fetch m.project where m.id.userId = :userId")  // Custom query to fetch all memberships for a given user ID, along with the associated project details. The query uses a join fetch to retrieve the project data in the same query, improving performance by avoiding lazy loading.
    List<Member> findByUserId(@Param("userId") Long userId);  // Method to find all memberships for a given user ID. It takes a userId parameter and returns a list of Member entities that match the specified user ID. The @Param annotation is used to bind the method parameter to the query parameter in the JPQL query.
}
