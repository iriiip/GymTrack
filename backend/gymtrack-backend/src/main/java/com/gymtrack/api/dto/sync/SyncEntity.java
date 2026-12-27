package com.gymtrack.api.dto.sync;

// Tipos de datos que se sincronizan.
// El orden importa: un ejercicio va antes que la rutina que lo usa, y una sesión antes que sus series.
public enum SyncEntity {
    EXERCISE,
    ROUTINE,
    WORKOUT_SESSION,
    PERFORMED_SET
}
