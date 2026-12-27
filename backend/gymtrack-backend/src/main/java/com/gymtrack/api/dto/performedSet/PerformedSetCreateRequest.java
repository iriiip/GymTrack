package com.gymtrack.api.dto.performedset;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record PerformedSetCreateRequest(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        @NotNull(message = "El sessionId es obligatorio")
        UUID sessionId,

        @NotNull(message = "El exerciseId es obligatorio")
        UUID exerciseId,

        @NotNull(message = "El número de serie es obligatorio")
        @Min(value = 1, message = "El número de serie debe ser al menos 1")
        Integer setNumber,

        @NotNull(message = "El peso es obligatorio")
        @DecimalMin(value = "0.0", message = "El peso no puede ser negativo")
        BigDecimal weightKg,

        @NotNull(message = "Las repeticiones son obligatorias")
        @Min(value = 0, message = "Las repeticiones no pueden ser negativas")
        Integer reps,

        @NotNull(message = "El estado completado es obligatorio")
        Boolean isCompleted
) {
}