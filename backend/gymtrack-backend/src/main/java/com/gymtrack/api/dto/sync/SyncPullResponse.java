package com.gymtrack.api.dto.sync;

import com.gymtrack.api.dto.exercise.ExerciseResponse;
import com.gymtrack.api.dto.performedSet.PerformedSetResponse;
import com.gymtrack.api.dto.routine.RoutineResponse;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionResponse;

import java.time.Instant;
import java.util.List;

/**
 * Todo lo que cambió en el servidor desde la última sincronización.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param nextSince       fecha que la app guarda y envía como {@code since} en la próxima sincronización
 * @param exercises       ejercicios nuevos o modificados
 * @param routines        rutinas nuevas o modificadas
 * @param workoutSessions sesiones nuevas o modificadas
 * @param performedSets   series nuevas o modificadas
 * @param deletions       datos que la app debe borrar
 */
public record SyncPullResponse(
        // La app lo guarda y lo envía como "since" en la próxima sincronización
        Instant nextSince,

        List<ExerciseResponse> exercises,
        List<RoutineResponse> routines,
        List<WorkoutSessionResponse> workoutSessions,
        List<PerformedSetResponse> performedSets,
        List<SyncDeletedItem> deletions
) {}
