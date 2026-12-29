package com.gymtrack.api.dto.sync;

/**
 * Tipos de datos que se sincronizan.
 *
 * <p>El orden importa: un ejercicio va antes que la rutina que lo usa, y una sesión antes que sus series.
 */
public enum SyncEntity {
    /** Ejercicio propio del usuario. */
    EXERCISE,
    /** Rutina de entrenamiento. */
    ROUTINE,
    /** Sesión de entrenamiento. */
    WORKOUT_SESSION,
    /** Serie hecha en una sesión. */
    PERFORMED_SET
}
