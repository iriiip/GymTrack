package com.gymtrack.api.dto.exercise;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ExerciseCreateRequest (

        @NotNull(message = "El id es obligatorio")
        UUID id,

        UUID userId,

        @NotBlank(message = "El nombre del ejercicio es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String name,

        @NotBlank(message = "El grupo muscular es obligatorio")
        @Size(max = 150, message = "El grupo muscular no puede superar los 150 caracteres")
        String muscleGroup,

        String description,

        @Size(max = 100, message = "La clave multimedia no puede superar los 100 caracteres")
        String mediaKey
) {}
