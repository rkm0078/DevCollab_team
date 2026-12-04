package com.devcollab.team.auth;

// Record representing a registration response, containing the user's ID, name, and email.

public record RegisterResponse(Long id, String name, String email) {
}
