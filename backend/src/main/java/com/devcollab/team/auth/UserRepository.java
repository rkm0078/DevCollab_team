package com.devcollab.team.auth;

import org.springframework.data.jpa.repository.JpaRepository;

// Repository interface for managing User entities. It extends JpaRepository to provide CRUD operations and custom query methods for the User entity.

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    // Custom query method to find a user by their email address. It returns an Optional containing the User if found, or an empty Optional if not found.

    java.util.Optional<User> findByEmail(String email);
}
