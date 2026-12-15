package com.gymtrack.api.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UserUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120)
        String name,

        @Positive(message = "El peso debe ser mayor que 0")
        BigDecimal weight,

        @Positive(message = "La altura debe ser mayor que 0")
        BigDecimal height
) {}