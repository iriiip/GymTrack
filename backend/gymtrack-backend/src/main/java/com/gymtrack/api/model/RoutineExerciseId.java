package com.gymtrack.api.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class RoutineExerciseId implements Serializable {

    private UUID routineId;
    private UUID exerciseId;

    public RoutineExerciseId() {
    }

    public RoutineExerciseId(UUID routineId, UUID exerciseId) {
        this.routineId = routineId;
        this.exerciseId = exerciseId;
    }

    public UUID getRoutineId() {
        return routineId;
    }

    public void setRoutineId(UUID routineId) {
        this.routineId = routineId;
    }

    public UUID getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(UUID exerciseId) {
        this.exerciseId = exerciseId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RoutineExerciseId that)) return false;
        return Objects.equals(routineId, that.routineId) && Objects.equals(exerciseId, that.exerciseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(routineId, exerciseId);
    }
}