package com.gymtrack.api.dto.sync;

import java.time.Instant;
import java.util.UUID;

/**
 * Dato que la app debe borrar de su base de datos local.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param type      tipo de dato
 * @param id        id del dato
 * @param deletedAt fecha en la que se borró
 */
public record SyncDeletedItem(
        SyncEntity type,
        UUID id,
        Instant deletedAt
) {}
