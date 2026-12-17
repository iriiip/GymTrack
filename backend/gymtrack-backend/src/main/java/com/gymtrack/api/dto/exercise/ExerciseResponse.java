package com.gymtrack.api.dto.exercise;

import com.gymtrack.api.model.Exercise;

import java.time.Instant;
import java.util.UUID;

public record ExerciseResponse (
        UUID id,
        UUID userId,
        String name,
        String muscleGroup,
        String description,
        String mediaKey,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {

    public static ExerciseResponse fromEntity(Exercise exercise) {
        return new ExerciseResponse(
                exercise.getId(),
                exercise.getUserId(),
                exercise.getName(),
                exercise.getMuscleGroup(),
                exercise.getDescription(),
                exercise.getMediaKey(),
                exercise.getCreatedAt(),
                exercise.getUpdatedAt(),
                exercise.getDeletedAt()
        );
    }
}
