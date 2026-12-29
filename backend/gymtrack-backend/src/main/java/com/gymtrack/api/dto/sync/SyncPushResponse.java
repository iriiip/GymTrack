package com.gymtrack.api.dto.sync;

import java.util.List;

/**
 * Respuesta al envío de cambios de la app.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param results un resultado por cada cambio recibido
 */
public record SyncPushResponse(
        List<SyncItemResult> results
) {}
