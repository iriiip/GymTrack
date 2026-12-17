package com.gymtrack.api.dto.routineexercise;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RoutineExerciseCreateRequest(
        @NotNull UUID routineId,
        @NotNull UUID exerciseId,
        @NotNull @Min(0) Integer orderIndex
) {
}