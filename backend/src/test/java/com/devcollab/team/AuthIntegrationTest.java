package com.devcollab.team;

import com.devcollab.team.auth.AuthController;
import com.devcollab.team.auth.AuthService;
import com.devcollab.team.auth.DuplicateEmailException;
import com.devcollab.team.auth.RegisterResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Integration test class for the AuthController. It tests the registration endpoint and verifies that it behaves correctly under various scenarios, such as successful registration, validation errors, and duplicate email handling.

class AuthIntegrationTest {

// Mocked AuthService to simulate the behavior of the authentication service during tests. It allows us to control the responses and exceptions thrown by the service.

    private AuthService authService;
    private MockMvc mockMvc;
    // Setup method to initialize the test environment before each test case. It creates a mocked AuthService and configures the MockMvc instance to use the AuthController with the mocked service.
    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService))
                .setValidator(validator)
                .build();
    }
// Test case to verify that a successful registration returns the expected response without including sensitive information like password hash. It mocks the AuthService to return a RegisterResponse and performs a POST request to the registration endpoint, asserting the response status and content.
    @Test
    void registersAccountWithoutReturningPasswordHash() throws Exception {
        when(authService.register(any())).thenReturn(
                new RegisterResponse(11L, "Mira", "mira@example.test"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" Mira \",\"email\":\"MIRA@example.test\",\"password\":\"demo-passphrase\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().json("{\"id\":11,\"name\":\"Mira\",\"email\":\"mira@example.test\"}"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }
// Test case to verify that attempting to register with an empty required field results in a bad request response. It performs a POST request to the registration endpoint with an empty name field and asserts the response status.
    @Test
    void rejectsEmptyRequiredField() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"mira@example.test\",\"password\":\"demo-passphrase\"}"))
                .andExpect(status().isBadRequest());
    }
// Test case to verify that attempting to register with a duplicate email address results in a conflict response. It mocks the AuthService to throw a DuplicateEmailException and performs a POST request to the registration endpoint, asserting the response status and error message.
    @Test
    void mapsDuplicateEmailToConflict() throws Exception {
        when(authService.register(any())).thenThrow(new DuplicateEmailException());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mira\",\"email\":\"mira@example.test\",\"password\":\"demo-passphrase\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("An account with this email already exists"));
    }
}
