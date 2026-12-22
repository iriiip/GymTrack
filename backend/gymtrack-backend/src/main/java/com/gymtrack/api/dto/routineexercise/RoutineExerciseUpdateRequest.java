package com.gymtrack.api.dto.routineexercise;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RoutineExerciseUpdateRequest(
        @NotNull @Min(0) Integer orderIndex
) {
}