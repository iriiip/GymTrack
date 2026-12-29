package com.gymtrack.api.controller;

import com.gymtrack.api.dto.auth.LoginRequest;
import com.gymtrack.api.dto.auth.LoginResponse;
import com.gymtrack.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de inicio de sesión.
 *
 * <p>Es público: es la única forma de conseguir el token que piden los demás endpoints.
 * La lógica está en {@link AuthService}.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Inicio de sesión con JWT")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Comprueba el email y la contraseña y devuelve un token JWT.
     *
     * @param request email y contraseña del usuario
     * @return 200 con el token, o 401 si los datos no son correctos
     */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener un token JWT")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
