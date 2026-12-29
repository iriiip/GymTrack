package com.gymtrack.api.dto.routine;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * Datos para cambiar una rutina.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param name        nombre nuevo
 * @param description descripción nueva, opcional
 * @param exerciseIds lista completa de ejercicios, en orden; sin ella, la rutina se queda sin ejercicios
 */
public record RoutineUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150)
        String name,

        String description,

        List<@NotNull UUID> exerciseIds
) {}