package com.gymtrack.api.dto.workoutSession;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Datos para cambiar una sesión de entrenamiento.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param startedAt  fecha y hora de inicio
 * @param finishedAt fecha y hora de fin; {@code null} si sigue en curso
 * @param notes      notas, opcionales
 */
public record WorkoutSessionUpdateRequest(
        @NotNull(message = "La fecha de inicio es obligatoria")
        Instant startedAt,

        Instant finishedAt,

        String notes
) {
    /**
     * Comprueba que la sesión no termina antes de empezar. Se ejecuta sola al validar la petición.
     *
     * @return {@code true} si las fechas son correctas o falta alguna
     */
    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "La fecha de fin no puede ser anterior a la de inicio")
    public boolean isFinishedAfterStarted() {
        return finishedAt == null || startedAt == null || !finishedAt.isBefore(startedAt);
    }
}
