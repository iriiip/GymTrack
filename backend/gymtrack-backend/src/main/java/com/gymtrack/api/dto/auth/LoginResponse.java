package com.gymtrack.api.dto.auth;

import java.util.UUID;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        UUID userId
) {}
