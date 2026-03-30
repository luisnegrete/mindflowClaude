package com.negrete.mindflow.dto.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Respuesta de los endpoints /register y /login.
 *
 * accessToken  → JWT de corta duración (1h). Se envía en cada request
 *                protegido como: Authorization: Bearer <accessToken>
 *
 * refreshToken → Token de larga duración (7d). Se usa ÚNICAMENTE en
 *                POST /auth/refresh para obtener un nuevo accessToken
 *                sin que el usuario vuelva a hacer login.
 */
@Data
@Builder
public class AuthResponse {

    private String accessToken;
    private String refreshToken;

    @Builder.Default
    private String tokenType = "Bearer";

    private String username;
    private String email;
    private Integer level;
    private Integer experiencePoints;
}