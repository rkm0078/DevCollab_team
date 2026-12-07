package com.devcollab.team.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Record representing a registration request, containing the user's name, email, and password. It includes validation annotations to ensure that the name and password are not blank, and that the email is valid.

public record RegisterRequest(
        @NotBlank(message = "name is required") String name,
        @NotBlank(message = "email is required") @Email(message = "email must be valid") String email,
        @NotBlank(message = "password is required") String password
) {
}
