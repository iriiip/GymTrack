package com.gymtrack.api.dto.user;

import com.gymtrack.api.model.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String name,
        BigDecimal weight,
        BigDecimal height,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getWeight(),
                user.getHeight(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}