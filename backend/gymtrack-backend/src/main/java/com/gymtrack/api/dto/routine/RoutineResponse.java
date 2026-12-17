package com.gymtrack.api.dto.routine;

import com.gymtrack.api.model.Routine;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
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
        // Se descartan ids nulos (y se tolera una lista nula) para evitar NullPointerException
        List<UUID> exerciseIds = routine.getExerciseIds() == null
                ? List.of()
                : routine.getExerciseIds().stream().filter(Objects::nonNull).toList();

        return new RoutineResponse(
                routine.getId(),
                routine.getUserId(),
                routine.getName(),
                routine.getDescription(),
                exerciseIds,
                routine.getCreatedAt(),
                routine.getUpdatedAt()
        );
    }
}