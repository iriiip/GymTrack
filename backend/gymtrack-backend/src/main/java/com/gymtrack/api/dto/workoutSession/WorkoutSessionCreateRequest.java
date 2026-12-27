package com.gymtrack.api.dto.workoutSession;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record WorkoutSessionCreateRequest(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        @NotNull(message = "El id del usuario es obligatorio")
        UUID userId,

        // Opcional: rutina desde la que se inicia la sesión
        UUID routineId,

        @NotNull(message = "La fecha de inicio es obligatoria")
        Instant startedAt,

        String notes
) {
}
