package com.libraryguy.auth.exception;

import com.libraryguy.auth.dto.AuthErrorResponse;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AuthErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fields = exception.getBindingResult().getFieldErrors().stream()
                .collect(java.util.stream.Collectors.toMap(
                        error -> error.getField().equals("passwordConfirmationValid")
                                ? "confirmPassword"
                                : error.getField(),
                        error -> error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage(),
                        (first, ignored) -> first));
        exception.getBindingResult().getGlobalErrors().stream().findFirst().ifPresent(error ->
                fields.put("confirmPassword", error.getDefaultMessage() == null
                        ? "Password and confirmation must match"
                        : error.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(new AuthErrorResponse("VALIDATION_FAILED", "Review the signup fields.", fields));
    }

    @ExceptionHandler(SignupException.class)
    public ResponseEntity<AuthErrorResponse> handleSignup(SignupException exception) {
        return ResponseEntity.status(exception.status())
                .body(new AuthErrorResponse(exception.code(), exception.getMessage(), Map.of()));
    }

}
