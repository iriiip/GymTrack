package com.gymtrack.api.dto.routineexercise;

import com.gymtrack.api.model.RoutineExercise;

import java.util.UUID;

public record RoutineExerciseResponse(
        UUID routineId,
        UUID exerciseId,
        Integer orderIndex
) {
    public static RoutineExerciseResponse fromEntity(RoutineExercise entity) {
        return new RoutineExerciseResponse(
                entity.getRoutineId(),
                entity.getExerciseId(),
                entity.getOrderIndex()
        );
    }
}