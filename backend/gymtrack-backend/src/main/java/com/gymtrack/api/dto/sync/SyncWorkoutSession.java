package com.gymtrack.api.dto.sync;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record SyncWorkoutSession(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        // updatedAt que tenía el dato cuando la app lo recibió. Null si lo ha creado la app.
        Instant baseUpdatedAt,

        // Opcional: rutina desde la que se inició la sesión. Solo se usa al crearla.
        UUID routineId,

        @NotNull(message = "La fecha de inicio es obligatoria")
        Instant startedAt,

        // Aquí sí se acepta al crear: sin conexión, el entrenamiento puede llegar ya terminado
        Instant finishedAt,

        String notes
) {
    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "La fecha de fin no puede ser anterior a la de inicio")
    public boolean isFinishedAfterStarted() {
        return finishedAt == null || startedAt == null || !finishedAt.isBefore(startedAt);
    }
}
