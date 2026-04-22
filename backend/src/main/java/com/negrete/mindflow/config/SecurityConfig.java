package com.negrete.mindflow.config;

import com.negrete.mindflow.security.JwtAuthenticationFilter;
import com.negrete.mindflow.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuración definitiva de Spring Security — S3.
 *
 * Reemplaza la SecurityConfig temporal de S2.
 *
 * Esquema de seguridad:
 * - Endpoints públicos:
 * /api/v1/auth/**, (registro/login)
 * /api/v1/health, (health check)
 * /swagger-ui/**, (Swagger UI)
 * /api-docs/** (OpenAPI docs)
 * /ws/** (WebSocket)
 * - Todo lo demás: requiere JWT válido en Authorization: Bearer <token>
 *
 * Stateless: sin sesiones HTTP — cada request se autentica
 * de forma independiente vía el JwtAuthenticationFilter.
 * DaoAuthenticationProvider conecta Spring Security con nuestra
 * implementación de UserDetailsService y el encoder BCrypt.
 * JwtAuthenticationFilter intercepta requests, extrae el JWT,
 * valida su firma y carga el usuario en el contexto de seguridad.
 * BCryptPasswordEncoder con strength 12 para un buen balance entre
 * seguridad y rendimiento en el hashing de contraseñas.
 * Esta configuración garantiza que solo usuarios autenticados con un JWT válido
 * puedan acceder a los endpoints protegidos, mientras que los endpoints
 * públicos permanecen accesibles sin autenticación, proporcionando una base
 * sólida para la seguridad de la API REST.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter;

    // ── Cadena de filtros de seguridad ───────────────────────────

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Públicos: auth, health y documentación
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/api/v1/health",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/api-docs/**",
                                "/ws/**")
                        .permitAll()
                        // Todo lo demás requiere autenticación
                        .anyRequest().authenticated())
                // Devolver 401 (no 403) cuando el token falta, es inválido o expiró
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write(
                                    "{\"status\":401,\"title\":\"Unauthorized\",\"detail\":\"JWT token expirado o inv\u00e1lido\"}");
                        }))
                // Registrar el filtro JWT antes del filtro de usuario/contraseña estándar
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── Proveedor de autenticación ───────────────────────────────

    /**
     * DaoAuthenticationProvider conecta Spring Security con nuestra
     * implementación de UserDetailsService y el encoder BCrypt.
     * Lo usa el AuthenticationManager durante el login.
     */
    @Bean
    DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── Beans de infraestructura ─────────────────────────────────

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * BCrypt con strength 12 — balance entre seguridad y velocidad.
     * Strength 10 = ~100ms, 12 = ~300ms por hash (adecuado para login).
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000", "http://192.168.1.136:3000",
                "https://8dcv86pq-3000.uks1.devtunnels.ms/",
                "https://crusader-list-livable.ngrok-free.dev/"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
