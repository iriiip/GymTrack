package com.gymtrack.api.dto.sync;

/**
 * Qué ha pasado con un cambio enviado por la app.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
public enum SyncStatus {
    /** El cambio se ha guardado. */
    APPLIED,
    /** Otro dispositivo lo cambió antes: gana el servidor, y la app recibe su versión en el pull. */
    CONFLICT,
    /** El cambio incumple una regla (no existe, es de otro usuario, nombre repetido...). */
    REJECTED
}
