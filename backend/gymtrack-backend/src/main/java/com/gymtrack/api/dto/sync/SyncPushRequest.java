package com.gymtrack.api.dto.sync;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Todo lo que cambió en la app mientras estaba sin conexión
public record SyncPushRequest(
        @Size(max = 1000) List<@NotNull @Valid SyncExercise> exercises,
        @Size(max = 1000) List<@NotNull @Valid SyncRoutine> routines,
        @Size(max = 1000) List<@NotNull @Valid SyncWorkoutSession> workoutSessions,
        @Size(max = 1000) List<@NotNull @Valid SyncPerformedSet> performedSets,
        @Size(max = 1000) List<@NotNull @Valid SyncDeletion> deletions
) {
    // La app solo envía las listas que tienen cambios: las que faltan se tratan como vacías
    public SyncPushRequest {
        exercises = exercises == null ? List.of() : exercises;
        routines = routines == null ? List.of() : routines;
        workoutSessions = workoutSessions == null ? List.of() : workoutSessions;
        performedSets = performedSets == null ? List.of() : performedSets;
        deletions = deletions == null ? List.of() : deletions;
    }
}
