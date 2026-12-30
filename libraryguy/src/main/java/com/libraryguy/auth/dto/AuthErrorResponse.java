package com.libraryguy.auth.dto;

import java.util.Map;

public record AuthErrorResponse(String code, String message, Map<String, String> fields) {}
