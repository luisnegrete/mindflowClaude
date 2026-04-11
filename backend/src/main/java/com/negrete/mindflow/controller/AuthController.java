package com.negrete.mindflow.controller;

import com.negrete.mindflow.dto.auth.AuthResponse;
import com.negrete.mindflow.dto.auth.LoginRequest;
import com.negrete.mindflow.dto.auth.RegisterRequest;
import com.negrete.mindflow.entity.User;
import com.negrete.mindflow.repository.UserRepository;
import com.negrete.mindflow.security.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Endpoints de autenticación — públicos (no requieren JWT).
 *
 * POST /api/v1/auth/register → crea cuenta nueva
 * POST /api/v1/auth/login → devuelve accessToken + refreshToken
 * POST /api/v1/auth/refresh → renueva el accessToken con el refreshToken
 * 
 * Registro: valida que email y username sean únicos, hashea la contraseña con
 * BCrypt, guarda el usuario y devuelve tokens JWT.
 * Login: autentica email + password usando AuthenticationManager, y si es
 * exitoso devuelve tokens JWT.
 * Refresh: valida el refreshToken, extrae el email, verifica que el usuario
 * exista y genera un nuevo accessToken.
 * Respuestas de error: conflictos en registro (409), credenciales inválidas en
 * login (401), refreshToken inválido o expirado (401), y validaciones de campos
 * (400).
 * Esta implementación proporciona una base sólida para la autenticación de
 * usuarios en la API REST, utilizando JWT para mantener un esquema de seguridad
 * stateless y escalable.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Registro, login y renovación de tokens")
public class AuthController {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtUtils jwtUtils;
        private final AuthenticationManager authenticationManager;

        // ── REGISTER ─────────────────────────────────────────────────

        @PostMapping("/register")
        @Operation(summary = "Registra un nuevo usuario")
        public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

                if (userRepository.existsByEmail(request.getEmail())) {
                        return ResponseEntity
                                        .status(HttpStatus.CONFLICT)
                                        .body(Map.of("error", "El email ya está registrado"));
                }

                if (userRepository.existsByUsername(request.getUsername())) {
                        return ResponseEntity
                                        .status(HttpStatus.CONFLICT)
                                        .body(Map.of("error", "El nombre de usuario ya está en uso"));
                }

                User newUser = User.builder()
                                .username(request.getUsername())
                                .email(request.getEmail())
                                .passwordHash(passwordEncoder.encode(request.getPassword()))
                                .build();

                userRepository.save(newUser);

                String accessToken = jwtUtils.generateAccessToken(newUser.getEmail());
                String refreshToken = jwtUtils.generateRefreshToken(newUser.getEmail());

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(AuthResponse.builder()
                                                .accessToken(accessToken)
                                                .refreshToken(refreshToken)
                                                .username(newUser.getUsername())
                                                .email(newUser.getEmail())
                                                .level(newUser.getLevel())
                                                .experiencePoints(newUser.getExperiencePoints())
                                                .build());
        }

        // ── LOGIN ─────────────────────────────────────────────────────

        @PostMapping("/login")
        @Operation(summary = "Autentica un usuario y devuelve tokens JWT")
        public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {

                // Verificar primero si el email existe para dar un mensaje específico
                if (!userRepository.existsByEmail(request.getEmail())) {
                        return ResponseEntity
                                        .status(HttpStatus.UNAUTHORIZED)
                                        .body(Map.of("error", "Correo electrónico no registrado"));
                }

                try {
                        Authentication auth = authenticationManager.authenticate(
                                        new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

                        UserDetails userDetails = (UserDetails) auth.getPrincipal();
                        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

                        String accessToken = jwtUtils.generateAccessToken(user.getEmail());
                        String refreshToken = jwtUtils.generateRefreshToken(user.getEmail());

                        return ResponseEntity.ok(AuthResponse.builder()
                                        .accessToken(accessToken)
                                        .refreshToken(refreshToken)
                                        .username(user.getUsername())
                                        .email(user.getEmail())
                                        .level(user.getLevel())
                                        .experiencePoints(user.getExperiencePoints())
                                        .build());

                } catch (BadCredentialsException e) {
                        return ResponseEntity
                                        .status(HttpStatus.UNAUTHORIZED)
                                        .body(Map.of("error", "Contraseña incorrecta"));
                }
        }

        // ── REFRESH TOKEN ─────────────────────────────────────────────

        @PostMapping("/refresh")
        @Operation(summary = "Renueva el accessToken usando el refreshToken")
        public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {

                String refreshToken = body.get("refreshToken");

                if (refreshToken == null || refreshToken.isBlank()) {
                        return ResponseEntity
                                        .badRequest()
                                        .body(Map.of("error", "refreshToken es requerido"));
                }

                try {
                        String email = jwtUtils.extractEmail(refreshToken);
                        User user = userRepository.findByEmail(email).orElseThrow();

                        String newAccessToken = jwtUtils.generateAccessToken(user.getEmail());

                        return ResponseEntity.ok(Map.of(
                                        "accessToken", newAccessToken,
                                        "tokenType", "Bearer"));

                } catch (Exception e) {
                        return ResponseEntity
                                        .status(HttpStatus.UNAUTHORIZED)
                                        .body(Map.of("error", "refreshToken inválido o expirado"));
                }
        }
}