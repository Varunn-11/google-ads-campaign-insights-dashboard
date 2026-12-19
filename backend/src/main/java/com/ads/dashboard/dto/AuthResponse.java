package com.ads.dashboard.dto;

import java.time.Instant;

public record AuthResponse(
    String token,
    String tokenType,
    UserProfileResponse user
) {
    public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        Instant createdAt
    ) {}
}
