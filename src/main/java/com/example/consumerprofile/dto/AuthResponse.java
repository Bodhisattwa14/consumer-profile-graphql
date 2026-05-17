package com.example.consumerprofile.dto;

public record AuthResponse(
        String accessToken,
        String tokenType
) {
}
