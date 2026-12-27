package com.gymtrack.api.dto.sync;

import com.gymtrack.api.dto.exercise.ExerciseResponse;
import com.gymtrack.api.dto.performedset.PerformedSetResponse;
import com.gymtrack.api.dto.routine.RoutineResponse;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionResponse;

import java.time.Instant;
import java.util.List;

// Todo lo que cambió en el servidor desde la última sincronización
public record SyncPullResponse(
        // La app lo guarda y lo envía como "since" en la próxima sincronización
        Instant nextSince,

        List<ExerciseResponse> exercises,
        List<RoutineResponse> routines,
        List<WorkoutSessionResponse> workoutSessions,
        List<PerformedSetResponse> performedSets,
        List<SyncDeletedItem> deletions
) {}
