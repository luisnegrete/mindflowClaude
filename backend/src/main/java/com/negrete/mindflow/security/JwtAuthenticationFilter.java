package com.negrete.mindflow.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro JWT que intercepta cada request HTTP una sola vez.
 *
 * Flujo por request:
 *   1. Lee el header "Authorization: Bearer <token>"
 *   2. Extrae el email del token
 *   3. Carga el usuario desde la BD vía UserDetailsService
 *   4. Valida token (firma + expiración + coincidencia de email)
 *   5. Si es válido → pone la autenticación en el SecurityContext
 *   6. Pasa al siguiente filtro de la cadena
 *
 * Si el token falta o es inválido, el filtro pasa silenciosamente
 * y Spring Security rechazará el request con 401 en los endpoints
 * protegidos (configurado en SecurityConfig).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // Si no hay header o no empieza con "Bearer ", pasar al siguiente filtro
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extraer el token (quitar el prefijo "Bearer ")
        final String token = authHeader.substring(7);

        try {
            final String email = jwtUtils.extractEmail(token);

            // Solo procesar si hay email y el SecurityContext no tiene autenticación previa
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                if (jwtUtils.isTokenValid(token, userDetails)) {
                    // Crear el objeto de autenticación y registrarlo en el contexto
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,                        // credentials = null (ya autenticado)
                                    userDetails.getAuthorities()
                            );
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            log.debug("No se pudo autenticar el token JWT: {}", e.getMessage());
            // No lanzamos excepción — el request continúa y Spring Security
            // devolverá 401 si el endpoint está protegido
        }

        filterChain.doFilter(request, response);
    }
}
