package com.libraryguy.auth.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.libraryguy.auth.exception.AuthExceptionHandler;
import com.libraryguy.auth.service.SupabaseSignupService;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class SignupControllerTest {

    private final AtomicReference<String> signupEmail = new AtomicReference<>();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        SupabaseSignupService signupService = new SupabaseSignupService(
                "http://localhost", "test-key", Duration.ofSeconds(2), Duration.ofSeconds(3)) {
            @Override
            public void signup(String email, String password) {
                signupEmail.set(email);
            }
        };
        mockMvc = MockMvcBuilders.standaloneSetup(new SignupController(signupService))
                .setControllerAdvice(new AuthExceptionHandler())
                .build();
    }

    @Test
    void acceptsValidSignupAndReturnsGenericVerificationMessage() throws Exception {
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType("application/json")
                        .content("""
                                {"email":"owner@example.com","password":"safe-password","confirmPassword":"safe-password"}
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(
                        "If signup succeeds, check your email for a verification link."));

        org.junit.jupiter.api.Assertions.assertEquals("owner@example.com", signupEmail.get());
    }

    @Test
    void rejectsMissingEmailWithoutCallingSignupService() throws Exception {
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType("application/json")
                        .content("""
                                {"password":"safe-password","confirmPassword":"safe-password"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fields.email").exists());

        org.junit.jupiter.api.Assertions.assertNull(signupEmail.get());
    }

    @Test
    void rejectsMalformedEmail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType("application/json")
                        .content("""
                                {"email":"not-an-email","password":"safe-password","confirmPassword":"safe-password"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fields.email").exists());
    }

    @Test
    void rejectsBlankPassword() throws Exception {
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType("application/json")
                        .content("""
                                {"email":"owner@example.com","password":" ","confirmPassword":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.password").exists());
    }

    @Test
    void reportsPasswordMismatchAgainstConfirmationField() throws Exception {
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType("application/json")
                        .content("""
                                {"email":"owner@example.com","password":"first-password","confirmPassword":"different-password"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fields.confirmPassword").value("Password and confirmation must match"));
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType("application/json")
                        .content("{not-json"))
                .andExpect(status().isBadRequest());
    }
}
