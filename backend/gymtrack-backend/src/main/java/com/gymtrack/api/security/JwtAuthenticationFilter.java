package com.gymtrack.api.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Filtro que lee el token JWT de cada petición e identifica al usuario.
 *
 * <p>Es como el control de la entrada: si el token de la cabecera {@code Authorization: Bearer ...} es
 * válido, deja apuntado quién es el usuario. Si falta o no es válido, la petición sigue sin usuario y
 * Spring Security responde 401 en los endpoints protegidos.
 *
 * <p>No lleva {@code @Component}: se crea en SecurityConfig para que no se registre dos veces.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * Identifica al usuario, si hay un token válido, y deja continuar la petición.
     *
     * @param request  petición recibida
     * @param response respuesta que se enviará
     * @param chain    resto de filtros por los que pasa la petición
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null && header.startsWith("Bearer ")) {
            try {
                UUID userId = jwtService.extractUserId(header.substring(7));
                // El "principal" es el UUID del usuario autenticado
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        userId, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException e) {
                // Token inválido o caducado: no se autentica y Spring responderá 401
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
