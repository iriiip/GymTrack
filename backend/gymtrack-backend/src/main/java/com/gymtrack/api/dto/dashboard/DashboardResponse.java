package com.gymtrack.api.dto.dashboard;

public record DashboardResponse(
        WorkoutStats week,
        WorkoutStats total,

        // Null si el usuario todavía no ha terminado ningún entrenamiento
        LastWorkout lastWorkout
) {}
