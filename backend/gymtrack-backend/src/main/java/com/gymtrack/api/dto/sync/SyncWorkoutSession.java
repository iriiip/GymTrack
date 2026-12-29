package com.gymtrack.api.dto.sync;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/**
 * Sesión de entrenamiento creada o modificada en la app.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param id            id de la sesión
 * @param baseUpdatedAt {@code updatedAt} que tenía el dato cuando la app lo recibió; {@code null} si lo ha creado la app
 * @param routineId     rutina desde la que se inició, opcional; solo se usa al crear la sesión
 * @param startedAt     fecha y hora de inicio
 * @param finishedAt    fecha y hora de fin; {@code null} si sigue en curso
 * @param notes         notas, opcionales
 */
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
