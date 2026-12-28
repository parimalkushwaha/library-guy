package com.libraryguy.auth.controller;

import com.libraryguy.auth.dto.SignupRequest;
import com.libraryguy.auth.dto.SignupResponse;
import com.libraryguy.auth.service.SupabaseSignupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class SignupController {

    private final SupabaseSignupService signupService;

    public SignupController(SupabaseSignupService signupService) {
        this.signupService = signupService;
    }

    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        signupService.signup(request.email(), request.password());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new SignupResponse("If signup succeeds, check your email for a verification link."));
    }
}
