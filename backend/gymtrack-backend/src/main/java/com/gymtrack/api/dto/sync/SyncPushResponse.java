package com.gymtrack.api.dto.sync;

import java.util.List;

/**
 * Respuesta al envío de cambios de la app.
 *
 * @param results un resultado por cada cambio recibido
 */
public record SyncPushResponse(
        List<SyncItemResult> results
) {}
