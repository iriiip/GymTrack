package com.gymtrack.api.dto.routine;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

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
