package com.gymtrack.api.dto.routine;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * Datos para crear una rutina.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param id          id generado por la app
 * @param userId      id del usuario; debe ser el autenticado
 * @param name        nombre de la rutina
 * @param description descripción, opcional
 * @param exerciseIds ids de los ejercicios, en orden y sin repetir; opcional
 */
public record RoutineCreateRequest(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        @NotNull(message = "El id del usuario es obligatorio")
        UUID userId,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150)
        String name,

        String description,

        // Ids de ejercicios en el orden en que se harán. Sin repetidos.
        List<@NotNull UUID> exerciseIds
) {}
