package com.gymtrack.api.dto.workoutSession;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/**
 * Datos para iniciar una sesión de entrenamiento.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param id        id generado por la app
 * @param userId    id del usuario; debe ser el autenticado
 * @param routineId rutina desde la que se inicia, opcional
 * @param startedAt fecha y hora de inicio
 * @param notes     notas, opcionales
 */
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
