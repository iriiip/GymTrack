package com.gymtrack.api.dto.sync;

public enum SyncStatus {
    // El cambio se ha guardado
    APPLIED,
    // Otro dispositivo lo cambió antes: gana el servidor, y la app recibe su versión en el pull
    CONFLICT,
    // El cambio incumple una regla (no existe, es de otro usuario, nombre repetido...)
    REJECTED
}
