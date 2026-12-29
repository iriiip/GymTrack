package com.gymtrack.api.dto.auth;

import java.util.UUID;

/**
 * Respuesta de un inicio de sesión correcto.
 *
 * @author Usama Rajil
 * @version 1.0.0
 * @param token            token JWT que la app envía en las demás peticiones
 * @param tokenType        tipo de token, siempre {@code Bearer}
 * @param expiresInSeconds segundos que dura el token
 * @param userId           id del usuario que ha iniciado sesión
 */
public record LoginResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        UUID userId
) {}
