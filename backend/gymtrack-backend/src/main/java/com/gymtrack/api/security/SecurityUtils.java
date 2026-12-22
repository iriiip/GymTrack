package com.gymtrack.api.security;

import com.gymtrack.api.exception.ForbiddenException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    // Id del usuario que hace la petición, sacado del token
    public static UUID currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UUID userId)) {
            throw new AuthenticationCredentialsNotFoundException("No hay un usuario autenticado");
        }
        return userId;
    }

    // Control de propiedad: el recurso debe pertenecer al usuario autenticado
    public static void requireOwner(UUID ownerId) {
        if (ownerId == null || !ownerId.equals(currentUserId())) {
            throw new ForbiddenException("No tienes permiso para acceder a este recurso");
        }
    }
}
