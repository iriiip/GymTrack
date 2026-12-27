package com.gymtrack.api.dto.performedSet;

import com.gymtrack.api.model.PerformedSet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PerformedSetResponse(
        UUID id,
        UUID sessionId,
        UUID exerciseId,
        Integer setNumber,
        BigDecimal weightKg,
        Integer reps,
        Boolean isCompleted,
        Instant updatedAt
) {
    public static PerformedSetResponse fromEntity(PerformedSet entity) {
        return new PerformedSetResponse(
                entity.getId(),
                entity.getSessionId(),
                entity.getExerciseId(),
                entity.getSetNumber(),
                entity.getWeightKg(),
                entity.getReps(),
                entity.getIsCompleted(),
                entity.getUpdatedAt()
        );
    }
}