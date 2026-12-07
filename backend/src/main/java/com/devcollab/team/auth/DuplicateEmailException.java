package com.devcollab.team.auth;

// Exception thrown when a user attempts to register with an email that already exists in the system.

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() {
        super("An account with this email already exists");
    }
}
