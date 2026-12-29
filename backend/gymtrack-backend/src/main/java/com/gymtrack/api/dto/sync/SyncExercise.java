package com.gymtrack.api.dto.sync;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/**
 * Ejercicio propio creado o modificado en la app.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param id            id del ejercicio
 * @param baseUpdatedAt {@code updatedAt} que tenía el dato cuando la app lo recibió; {@code null} si lo ha creado la app
 * @param name          nombre
 * @param muscleGroup   grupo muscular
 * @param description   descripción, opcional
 * @param mediaKey      clave de la imagen o el vídeo, opcional
 */
public record SyncExercise(
        @NotNull(message = "El id es obligatorio")
        UUID id,

        // updatedAt que tenía el dato cuando la app lo recibió. Null si lo ha creado la app.
        Instant baseUpdatedAt,

        @NotBlank(message = "El nombre del ejercicio es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String name,

        @NotBlank(message = "El grupo muscular es obligatorio")
        @Size(max = 60, message = "El grupo muscular no puede superar los 60 caracteres")
        String muscleGroup,

        String description,

        @Size(max = 100, message = "La clave multimedia no puede superar los 100 caracteres")
        String mediaKey
) {}
