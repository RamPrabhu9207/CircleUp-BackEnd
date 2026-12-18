package com.circleup.auth.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AuthResponse(
        UUID userId,
        String email,
        String displayName,
        String accessToken,
        String tokenType,
        Instant accessTokenExpiresAt,
        String refreshToken
) {}
