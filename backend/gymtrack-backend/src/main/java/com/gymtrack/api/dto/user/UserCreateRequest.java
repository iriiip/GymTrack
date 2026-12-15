package com.gymtrack.api.dto.user;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record UserCreateRequest(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "Formato de email inválido")
        @Size(max = 255)
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
        String password,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120)
        String name,

        @Positive(message = "El peso debe ser mayor que 0")
        BigDecimal weight,

        @Positive(message = "La altura debe ser mayor que 0")
        BigDecimal height
) {}