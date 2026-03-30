package com.negrete.mindflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de Spring Security — Fase S2 (temporal).
 *
 * PROPÓSITO: Deshabilitar la seguridad durante el desarrollo del core
 * backend (S2-S3) para poder probar los endpoints sin token.
 *
 * TODO S3: Esta clase será reemplazada por la configuración JWT real:
 *   - Se añadirá JwtAuthenticationFilter antes de UsernamePasswordAuthenticationFilter
 *   - Se protegerán todos los endpoints excepto /api/v1/auth/**
 *   - Se configurará CORS para el frontend Next.js
 *
 * IMPORTANTE: Esta configuración NUNCA debe llegar a producción.
 * El comentario "TODO S3" sirve como recordatorio explícito.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Deshabilita CSRF: no aplica a APIs REST stateless
            // (CSRF protege formularios HTML con estado de sesión,
            //  que no usamos — nuestra API es stateless con JWT)
            .csrf(AbstractHttpConfigurer::disable)

            // Sin estado de sesión: cada request se autentica
            // de forma independiente (preparación para JWT en S3)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // TODO S3: reemplazar authorizeHttpRequests con:
            //   .requestMatchers("/api/v1/auth/**").permitAll()
            //   .requestMatchers("/api-docs/**", "/swagger-ui/**").permitAll()
            //   .anyRequest().authenticated()
            .authorizeHttpRequests(auth ->
                // S2: permite todo sin autenticación
                auth.anyRequest().permitAll()
            );

        return http.build();
    }
}
