package com.gymtrack.api.service;

import com.gymtrack.api.dto.auth.LoginRequest;
import com.gymtrack.api.dto.auth.LoginResponse;
import com.gymtrack.api.model.User;
import com.gymtrack.api.repository.UserRepository;
import com.gymtrack.api.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica del inicio de sesión.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Comprueba el email y la contraseña y crea un token.
     *
     * <p>La contraseña está cifrada con BCrypt, así que no se descifra: se comprueba si la que llega
     * corresponde a la guardada.
     *
     * @param request email y contraseña del usuario
     * @return token, su duración en segundos y el id del usuario
     * @throws BadCredentialsException si el email o la contraseña no son correctos
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Mismo mensaje si falla el email o la contraseña, para no revelar qué emails existen
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Email o contraseña incorrectos"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Email o contraseña incorrectos");
        }

        String token = jwtService.generateToken(user.getId());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs() / 1000, user.getId());
    }
}
