package com.gymtrack.api.dto.workoutSession;

import com.gymtrack.api.model.WorkoutSession;

import java.time.Instant;
import java.util.UUID;

/**
 * Sesión de entrenamiento que devuelve la API.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param id         id de la sesión
 * @param userId     id de su dueño
 * @param routineId  rutina que se usó, o {@code null} si se entrenó sin rutina
 * @param startedAt  fecha y hora de inicio
 * @param finishedAt fecha y hora de fin, o {@code null} si sigue en curso
 * @param notes      notas, pueden ser {@code null}
 * @param updatedAt  fecha de la última modificación
 */
public record WorkoutSessionResponse(
        UUID id,
        UUID userId,
        UUID routineId,
        Instant startedAt,
        Instant finishedAt,
        String notes,
        Instant updatedAt
) {
    /**
     * Convierte la entidad de la base de datos en la respuesta de la API.
     *
     * @param session sesión guardada
     * @return datos que recibe la app
     */
    public static WorkoutSessionResponse fromEntity(WorkoutSession session) {
        return new WorkoutSessionResponse(
                session.getId(),
                session.getUserId(),
                session.getRoutineId(),
                session.getStartedAt(),
                session.getFinishedAt(),
                session.getNotes(),
                session.getUpdatedAt()
        );
    }
}
