package com.gymtrack.api.dto.sync;

import java.time.Instant;
import java.util.UUID;

// Un dato que la app debe borrar de su base de datos local
public record SyncDeletedItem(
        SyncEntity type,
        UUID id,
        Instant deletedAt
) {}
