package com.gymtrack.api.dto.sync;

import java.time.Instant;
import java.util.UUID;

// Qué ha pasado con cada cambio que envió la app
public record SyncItemResult(
        SyncEntity type,
        UUID id,
        SyncStatus status,

        // Versión nueva del dato. La app la guarda y la envía como baseUpdatedAt la próxima vez.
        Instant updatedAt,

        // Motivo, si no se ha guardado
        String message
) {
    public static SyncItemResult applied(SyncEntity type, UUID id, Instant updatedAt) {
        return new SyncItemResult(type, id, SyncStatus.APPLIED, updatedAt, null);
    }

    public static SyncItemResult conflict(SyncEntity type, UUID id) {
        return new SyncItemResult(type, id, SyncStatus.CONFLICT, null,
                "El dato ha cambiado en otro dispositivo");
    }

    public static SyncItemResult rejected(SyncEntity type, UUID id, String message) {
        return new SyncItemResult(type, id, SyncStatus.REJECTED, null, message);
    }
}
