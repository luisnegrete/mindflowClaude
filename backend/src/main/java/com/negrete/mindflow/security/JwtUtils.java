package com.negrete.mindflow.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utilidades para generar y validar JSON Web Tokens (JWT).
 *
 * Genera dos tipos de tokens:
 *   - accessToken  → corta duración (JWT_EXPIRATION_MS, por defecto 1h)
 *                    Contiene el email del usuario como subject.
 *   - refreshToken → larga duración (7 días)
 *                    Se usa solo en /auth/refresh para renovar el accessToken.
 *
 * La clave secreta (JWT_SECRET) se lee del .env.
 * En producción debe ser un string aleatorio de al menos 64 caracteres.
 */
@Slf4j
@Component
public class JwtUtils {

    // Duración del refreshToken: 7 días en milisegundos
    private static final long REFRESH_EXPIRATION_MS = 7L * 24 * 60 * 60 * 1000;

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    @Value("${security.jwt.expiration-ms}")
    private long jwtExpirationMs;

    // ── Construcción de la clave criptográfica ───────────────────
    // HMAC-SHA256 requiere una clave de al menos 256 bits (32 bytes).
    // Keys.hmacShaKeyFor garantiza que la clave sea válida para HS256.
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // ── Generación ───────────────────────────────────────────────

    public String generateAccessToken(String email) {
        return buildToken(email, jwtExpirationMs);
    }

    public String generateRefreshToken(String email) {
        return buildToken(email, REFRESH_EXPIRATION_MS);
    }

    private String buildToken(String subject, long expirationMs) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(subject)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    // ── Extracción ───────────────────────────────────────────────

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ── Validación ───────────────────────────────────────────────

    /**
     * Valida que el token sea correcto y que corresponda al usuario.
     * Devuelve false si el token está expirado, mal firmado o malformado.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String email = extractEmail(token);
            return email.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Token JWT inválido: {}", e.getMessage());
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }
}