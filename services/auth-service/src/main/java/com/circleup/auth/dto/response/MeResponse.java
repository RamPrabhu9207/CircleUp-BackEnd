package com.circleup.auth.dto.response;

import java.util.UUID;

public record MeResponse(UUID userId, String email, String displayName) {}
