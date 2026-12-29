package com.gymtrack.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Crea y comprueba los tokens JWT.
 *
 * <p>El token va firmado con una clave secreta. Se puede leer, pero no cambiar: si alguien lo modifica,
 * la firma deja de coincidir y se rechaza.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;

    /**
     * Prepara la clave de firma con los valores de la configuración.
     *
     * @param secret       clave secreta ({@code jwt.secret}), de al menos 32 caracteres
     * @param expirationMs duración del token en milisegundos ({@code jwt.expiration-ms})
     * @throws IllegalStateException si la clave es demasiado corta
     */
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long expirationMs) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("jwt.secret debe tener al menos 32 caracteres");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expirationMs = expirationMs;
    }

    /**
     * Crea un token para un usuario. Su id va en el campo {@code subject}.
     *
     * @param userId id del usuario que ha iniciado sesión
     * @return token firmado, con fecha de caducidad
     */
    public String generateToken(UUID userId) {
        Date now = new Date();
        return Jwts.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(key)
                .compact();
    }

    /**
     * Comprueba la firma y la caducidad del token y saca de él el id del usuario.
     *
     * @param token token sin el prefijo {@code Bearer}
     * @return id del usuario
     * @throws io.jsonwebtoken.JwtException si el token no es válido, está manipulado o ha caducado
     */
    public UUID extractUserId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return UUID.fromString(claims.getSubject());
    }

    /**
     * Devuelve la duración de los tokens.
     *
     * @return duración en milisegundos
     */
    public long getExpirationMs() {
        return expirationMs;
    }
}
