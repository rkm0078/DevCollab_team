package com.devcollab.team.project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, MemberId> {

    @Query("select m from Member m join fetch m.project where m.id.userId = :userId")
    List<Member> findByUserId(@Param("userId") Long userId);

    Optional<Member> findByIdProjectIdAndIdUserId(
            Long projectId,
            Long userId
    );
}