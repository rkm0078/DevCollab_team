package com.devcollab.team.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

// Controller for handling requests related to the currently authenticated user.

@RestController
@RequestMapping("/api/me")
public class CurrentUserController {

    // Dependency for CurrentUserController, which is the UserRepository.

    private final UserRepository userRepository;

    public CurrentUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Endpoint to retrieve the currently authenticated user's information. It uses the Authentication object to get the user's ID and fetches the user details from the UserRepository.

    @GetMapping
    public UserResponse currentUser(Authentication authentication) {
        long userId;
        try {
            userId = Long.parseLong(authentication.getName());
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
// Fetch the user from the repository using the extracted user ID. If the user is not found, throw an exception indicating invalid credentials.
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
// Record to represent the response containing the user's ID, name, and email.
    public record UserResponse(Long id, String name, String email) {
    }
}
