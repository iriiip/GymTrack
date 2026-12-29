package com.gymtrack.api.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Datos que envía la app para iniciar sesión.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param email    email del usuario
 * @param password contraseña tal como la escribe el usuario
 */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "Formato de email inválido")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {}
