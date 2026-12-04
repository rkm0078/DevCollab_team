package com.devcollab.team.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Record representing a login request, containing the user's email and password. It includes validation annotations to ensure that the email is valid and that both fields are not blank.

public record LoginRequest(
        @NotBlank(message = "email is required") @Email(message = "email must be valid") String email,
        @NotBlank(message = "password is required") String password
) {
}
