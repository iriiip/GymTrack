package com.gymtrack.api.exception;

/**
 * Error para cuando un usuario intenta acceder a un dato que no es suyo.
 *
 * <p>{@link GlobalExceptionHandler} lo convierte en una respuesta 403.
 */
public class ForbiddenException extends RuntimeException {
    /**
     * Crea el error con el motivo.
     *
     * @param message explicación que recibe el cliente
     */
    public ForbiddenException(String message) {
        super(message);
    }
}
