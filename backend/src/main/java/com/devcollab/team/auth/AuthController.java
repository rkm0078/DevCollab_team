package com.devcollab.team.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Controller for handling authentication-related endpoints, such as registration and login.

@RestController
@RequestMapping("/api/auth")
public class AuthController {

// Constructor for AuthController, which takes an AuthService as a dependency.

    private final AuthService authService;

    public AuthController(AuthService authService) { // The constructor for the AuthController class, which takes an AuthService as a parameter. This allows the controller to delegate authentication-related operations to the AuthService.
        this.authService = authService;
    }

// Endpoint for user registration. Accepts a RegisterRequest and returns a RegisterResponse.    

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) { // The @Valid annotation ensures that the request body is validated against the constraints defined in the RegisterRequest record. If validation fails, a MethodArgumentNotValidException will be thrown, which can be handled globally or by a specific exception handler.
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));  // The ResponseEntity.status(HttpStatus.CREATED) sets the HTTP status code to 201 Created, indicating that a new resource (user) has been successfully created. The body(authService.register(request)) sets the response body to the result of the register method in the AuthService, which returns a RegisterResponse containing the newly created user's information.
    }
// Endpoint for user login. Accepts a LoginRequest and returns a LoginResponse containing a JWT token.
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {  // The @Valid annotation ensures that the request body is validated against the constraints defined in the LoginRequest record. If validation fails, a MethodArgumentNotValidException will be thrown, which can be handled globally or by a specific exception handler.
        return new LoginResponse(authService.login(request)); // The authService.login(request) method is called to authenticate the user and generate a JWT token. The resulting token is then wrapped in a LoginResponse object, which is returned as the response body.
    }
// Exception handler for DuplicateEmailException. Returns a 409 Conflict status with an error message.
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateEmail(DuplicateEmailException exception) { // The @ExceptionHandler annotation indicates that this method will handle exceptions of type DuplicateEmailException. When such an exception is thrown, this method will be invoked to handle it and return an appropriate response.
        return ResponseEntity.status(HttpStatus.CONFLICT) // The ResponseEntity.status(HttpStatus.CONFLICT) sets the HTTP status code to 409 Conflict, indicating that the request could not be completed due to a conflict with the current state of the resource (in this case, a duplicate email). The body(Map.of("message", exception.getMessage())) sets the response body to a map containing an error message extracted from the exception.
                .body(Map.of("message", exception.getMessage()));  // The body(Map.of("message", exception.getMessage())) sets the response body to a map containing an error message extracted from the exception. This provides the client with information about the nature of the conflict, specifically that the email address is already in use.
    }
// Exception handler for InvalidCredentialsException. Returns a 401 Unauthorized status with an error message.
    @ExceptionHandler(InvalidCredentialsException.class)  // The @ExceptionHandler annotation indicates that this method will handle exceptions of type InvalidCredentialsException. When such an exception is thrown, this method will be invoked to handle it and return an appropriate response.
    public ResponseEntity<Map<String, String>> handleInvalidCredentials(InvalidCredentialsException exception) {  // The handleInvalidCredentials method is responsible for handling InvalidCredentialsException. It returns a ResponseEntity with a 401 Unauthorized status and a message indicating that the provided credentials are invalid.
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)  // The ResponseEntity.status(HttpStatus.UNAUTHORIZED) sets the HTTP status code to 401 Unauthorized, indicating that the request requires user authentication and that the provided credentials are invalid. The body(Map.of("message", exception.getMessage())) sets the response body to a map containing an error message extracted from the exception.
                .body(Map.of("message", exception.getMessage()));  // The body(Map.of("message", exception.getMessage())) sets the response body to a map containing an error message extracted from the exception. This provides the client with information about the nature of the authentication failure, specifically that the provided credentials are invalid.
    }

    public record LoginResponse(String token) {
    }
}
