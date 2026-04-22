package com.coursework.riskmanagement.application.dto.response;

import java.util.Set;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn,
        String username,
        String email,
        Set<String> roles
) {
    public AuthResponse(String accessToken, String refreshToken, Long expiresIn, String username, String email, Set<String> roles) {
        this(accessToken, refreshToken, "Bearer", expiresIn, username, email, roles);
    }
}
