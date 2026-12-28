package com.gymtrack.api.dto.dashboard;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LastWorkout(
        UUID sessionId,

        // Null si se entrenó sin rutina
        String routineName,

        Instant startedAt,
        Instant finishedAt,
        long minutes,
        BigDecimal volumeKg
) {}
