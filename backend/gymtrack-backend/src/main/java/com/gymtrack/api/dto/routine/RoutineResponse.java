package com.gymtrack.api.dto.routine;

import com.gymtrack.api.model.Routine;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Rutina que devuelve la API.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param id          id de la rutina
 * @param userId      id de su dueño
 * @param name        nombre
 * @param description descripción, puede ser {@code null}
 * @param exerciseIds ids de los ejercicios, en orden
 * @param createdAt   fecha de creación
 * @param updatedAt   fecha de la última modificación
 */
public record RoutineResponse(
        UUID id,
        UUID userId,
        String name,
        String description,
        List<UUID> exerciseIds,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * Convierte la entidad de la base de datos en la respuesta de la API.
     *
     * @param routine rutina guardada
     * @return datos que recibe la app
     */
    public static RoutineResponse fromEntity(Routine routine) {
        // Se descartan ids nulos (y se tolera una lista nula) para evitar NullPointerException
        List<UUID> exerciseIds = routine.getExerciseIds() == null
                ? List.of()
                : routine.getExerciseIds().stream().filter(Objects::nonNull).toList();

        return new RoutineResponse(
                routine.getId(),
                routine.getUserId(),
                routine.getName(),
                routine.getDescription(),
                exerciseIds,
                routine.getCreatedAt(),
                routine.getUpdatedAt()
        );
    }
}