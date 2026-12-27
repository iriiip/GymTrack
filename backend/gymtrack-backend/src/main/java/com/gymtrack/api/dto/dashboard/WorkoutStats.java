package com.gymtrack.api.dto.dashboard;

import java.math.BigDecimal;

// Resumen de un periodo: esta semana o desde siempre
public record WorkoutStats(
        long workouts,
        long minutes,

        // Suma de peso x repeticiones de las series completadas
        BigDecimal volumeKg
) {}
