package com.booknplay.auth.dto;

public record AuthResponse(String accessToken, long expiresInSeconds) {
}

