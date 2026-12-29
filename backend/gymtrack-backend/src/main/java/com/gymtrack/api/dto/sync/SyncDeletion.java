package com.gymtrack.api.dto.sync;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/**
 * Dato que se borró en la app mientras estaba sin conexión.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param type          tipo de dato
 * @param id            id del dato
 * @param baseUpdatedAt {@code updatedAt} que tenía el dato cuando la app lo recibió
 */
public record SyncDeletion(
        @NotNull(message = "El tipo es obligatorio")
        SyncEntity type,

        @NotNull(message = "El id es obligatorio")
        UUID id,

        // updatedAt que tenía el dato cuando la app lo recibió
        Instant baseUpdatedAt
) {}
