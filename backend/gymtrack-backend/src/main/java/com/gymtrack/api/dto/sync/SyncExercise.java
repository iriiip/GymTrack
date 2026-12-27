package com.gymtrack.api.dto.sync;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record SyncExercise(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        // updatedAt que tenía el dato cuando la app lo recibió. Null si lo ha creado la app.
        Instant baseUpdatedAt,

        @NotBlank(message = "El nombre del ejercicio es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String name,

        @NotBlank(message = "El grupo muscular es obligatorio")
        @Size(max = 60, message = "El grupo muscular no puede superar los 60 caracteres")
        String muscleGroup,

        String description,

        @Size(max = 100, message = "La clave multimedia no puede superar los 100 caracteres")
        String mediaKey
) {}
