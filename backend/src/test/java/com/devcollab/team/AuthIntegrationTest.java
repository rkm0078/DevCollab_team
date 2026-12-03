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

class AuthIntegrationTest {

    private AuthService authService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService))
                .setValidator(validator)
                .build();
    }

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

    @Test
    void rejectsEmptyRequiredField() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"mira@example.test\",\"password\":\"demo-passphrase\"}"))
                .andExpect(status().isBadRequest());
    }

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
