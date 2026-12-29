package com.gymtrack.api.dto.sync;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Todo lo que cambió en la app mientras estaba sin conexión, con un máximo de 1000 elementos por lista.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param exercises       ejercicios creados o modificados
 * @param routines        rutinas creadas o modificadas
 * @param workoutSessions sesiones creadas o modificadas
 * @param performedSets   series creadas o modificadas
 * @param deletions       datos borrados
 */
public record SyncPushRequest(
        @Size(max = 1000) List<@NotNull @Valid SyncExercise> exercises,
        @Size(max = 1000) List<@NotNull @Valid SyncRoutine> routines,
        @Size(max = 1000) List<@NotNull @Valid SyncWorkoutSession> workoutSessions,
        @Size(max = 1000) List<@NotNull @Valid SyncPerformedSet> performedSets,
        @Size(max = 1000) List<@NotNull @Valid SyncDeletion> deletions
) {
    /** Convierte en listas vacías las que faltan, porque la app solo envía las que tienen cambios. */
    public SyncPushRequest {
        exercises = exercises == null ? List.of() : exercises;
        routines = routines == null ? List.of() : routines;
        workoutSessions = workoutSessions == null ? List.of() : workoutSessions;
        performedSets = performedSets == null ? List.of() : performedSets;
        deletions = deletions == null ? List.of() : deletions;
    }
}
