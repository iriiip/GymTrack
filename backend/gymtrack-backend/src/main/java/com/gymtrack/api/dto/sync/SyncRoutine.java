package com.gymtrack.api.dto.sync;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SyncRoutine(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        // updatedAt que tenía el dato cuando la app lo recibió. Null si lo ha creado la app.
        Instant baseUpdatedAt,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String name,

        String description,

        // Obligatoria (aunque vaya vacía): si faltara, la rutina se quedaría sin ejercicios
        @NotNull(message = "La lista de ejercicios es obligatoria")
        List<@NotNull UUID> exerciseIds
) {}
