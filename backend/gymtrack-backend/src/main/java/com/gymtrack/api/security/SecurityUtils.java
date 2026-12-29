package com.gymtrack.api.security;

import com.gymtrack.api.exception.ForbiddenException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

/**
 * Métodos de ayuda para saber quién hace la petición y comprobar que los datos son suyos.
 *
 * <p>Solo tiene métodos estáticos, por eso el constructor es privado.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
public final class SecurityUtils {
    private SecurityUtils() {
    }

    /**
     * Devuelve el id del usuario que hace la petición, sacado de su token.
     *
     * @return id del usuario autenticado
     * @throws AuthenticationCredentialsNotFoundException si no hay un usuario autenticado
     */
    public static UUID currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UUID userId)) {
            throw new AuthenticationCredentialsNotFoundException("No hay un usuario autenticado");
        }
        return userId;
    }

    /**
     * Comprueba que un dato pertenece al usuario que hace la petición.
     *
     * <p>Un dueño nulo tampoco se acepta. Así nadie puede cambiar los ejercicios del catálogo oficial,
     * que no tienen dueño.
     *
     * @param ownerId id del dueño del dato
     * @throws ForbiddenException si el dato no es del usuario autenticado
     */
    public static void requireOwner(UUID ownerId) {
        if (ownerId == null || !ownerId.equals(currentUserId())) {
            throw new ForbiddenException("No tienes permiso para acceder a este recurso");
        }
    }
}
