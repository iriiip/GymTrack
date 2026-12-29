package com.gymtrack.api.dto.sync;

import java.time.Instant;
import java.util.UUID;

/**
 * Resultado de cada cambio que envió la app.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param type      tipo de dato
 * @param id        id del dato
 * @param status    qué ha pasado con el cambio
 * @param updatedAt versión nueva del dato, que la app guarda y envía como {@code baseUpdatedAt} la próxima vez
 * @param message   motivo, si el cambio no se ha guardado
 */
public record SyncItemResult(
        SyncEntity type,
        UUID id,
        SyncStatus status,

        // Versión nueva del dato. La app la guarda y la envía como baseUpdatedAt la próxima vez.
        Instant updatedAt,

        // Motivo, si no se ha guardado
        String message
) {
    /**
     * Resultado de un cambio guardado.
     *
     * @param type      tipo de dato
     * @param id        id del dato
     * @param updatedAt versión nueva del dato; {@code null} si se acaba de borrar
     * @return resultado con estado {@code APPLIED}
     */
    public static SyncItemResult applied(SyncEntity type, UUID id, Instant updatedAt) {
        return new SyncItemResult(type, id, SyncStatus.APPLIED, updatedAt, null);
    }

    /**
     * Resultado de un cambio que no se guarda porque el dato cambió antes en otro dispositivo.
     *
     * @param type tipo de dato
     * @param id   id del dato
     * @return resultado con estado {@code CONFLICT}
     */
    public static SyncItemResult conflict(SyncEntity type, UUID id) {
        return new SyncItemResult(type, id, SyncStatus.CONFLICT, null,
                "El dato ha cambiado en otro dispositivo");
    }

    /**
     * Resultado de un cambio que incumple una regla.
     *
     * @param type    tipo de dato
     * @param id      id del dato
     * @param message motivo del rechazo
     * @return resultado con estado {@code REJECTED}
     */
    public static SyncItemResult rejected(SyncEntity type, UUID id, String message) {
        return new SyncItemResult(type, id, SyncStatus.REJECTED, null, message);
    }
}
