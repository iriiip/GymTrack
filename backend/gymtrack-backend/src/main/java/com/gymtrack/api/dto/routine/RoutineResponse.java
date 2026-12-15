package com.gymtrack.api.dto.routine;

import com.gymtrack.api.model.Routine;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoutineResponse(
        UUID id,
        UUID userId,
        String name,
        String description,
        List<UUID> exerciseIds,
        Instant createdAt,
        Instant updatedAt
) {
    public static RoutineResponse fromEntity(Routine routine) {
        return new RoutineResponse(
                routine.getId(),
                routine.getUserId(),
                routine.getName(),
                routine.getDescription(),
                List.copyOf(routine.getExerciseIds()),
                routine.getCreatedAt(),
                routine.getUpdatedAt()
        );
    }
}