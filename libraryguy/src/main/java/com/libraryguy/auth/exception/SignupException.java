package com.libraryguy.auth.exception;

import org.springframework.http.HttpStatus;

public class SignupException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    private SignupException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static SignupException providerNotConfigured() {
        return new SignupException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "AUTH_PROVIDER_NOT_CONFIGURED",
                "Signup is temporarily unavailable.");
    }

    public static SignupException providerUnavailable() {
        return new SignupException(
                HttpStatus.BAD_GATEWAY, "AUTH_PROVIDER_UNAVAILABLE", "Signup could not be completed.");
    }

    public static SignupException requestRejected() {
        return new SignupException(
                HttpStatus.BAD_REQUEST, "SIGNUP_REJECTED", "Signup could not be completed.");
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }
}
