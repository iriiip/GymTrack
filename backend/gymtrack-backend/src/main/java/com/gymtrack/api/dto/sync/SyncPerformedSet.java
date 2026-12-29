package com.gymtrack.api.dto.sync;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Serie creada o modificada en la app.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param id            id de la serie
 * @param baseUpdatedAt {@code updatedAt} que tenía el dato cuando la app lo recibió; {@code null} si lo ha creado la app
 * @param sessionId     sesión a la que pertenece; solo se usa al crear la serie
 * @param exerciseId    ejercicio que se hizo; solo se usa al crear la serie
 * @param setNumber     número de serie, desde 1
 * @param weightKg      peso en kilos
 * @param reps          repeticiones
 * @param isCompleted   si la serie se completó
 */
public record SyncPerformedSet(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        // updatedAt que tenía el dato cuando la app lo recibió. Null si lo ha creado la app.
        Instant baseUpdatedAt,

        // Sesión y ejercicio solo se usan al crear la serie
        @NotNull(message = "El sessionId es obligatorio")
        UUID sessionId,

        @NotNull(message = "El exerciseId es obligatorio")
        UUID exerciseId,

        @NotNull(message = "El número de serie es obligatorio")
        @Min(value = 1, message = "El número de serie debe ser al menos 1")
        Integer setNumber,

        @NotNull(message = "El peso es obligatorio")
        @DecimalMin(value = "0.0", message = "El peso no puede ser negativo")
        @Digits(integer = 4, fraction = 2, message = "El peso admite 4 cifras enteras y 2 decimales")
        BigDecimal weightKg,

        @NotNull(message = "Las repeticiones son obligatorias")
        @Min(value = 0, message = "Las repeticiones no pueden ser negativas")
        Integer reps,

        @NotNull(message = "El estado completado es obligatorio")
        Boolean isCompleted
) {}
