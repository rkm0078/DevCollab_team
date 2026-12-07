package com.devcollab.team.auth;

// Exception thrown when a user attempts to log in with invalid credentials.

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid credentials");
    }
}
