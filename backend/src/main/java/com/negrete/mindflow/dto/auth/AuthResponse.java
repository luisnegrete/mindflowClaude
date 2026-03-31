package com.negrete.mindflow.dto.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Respuesta de los endpoints /register y /login.
 *
 * accessToken → JWT de corta duración (1h). Se envía en cada request
 * protegido como: Authorization: Bearer <accessToken>
 *
 * refreshToken → Token de larga duración (7d). Se usa ÚNICAMENTE en
 * POST /auth/refresh para obtener un nuevo accessToken
 * sin que el usuario vuelva a hacer login.
 * tokenType → Siempre "Bearer", para indicar el esquema de autenticación.
 * username, email, level, experiencePoints → información del usuario
 * autenticado,
 * útil para mostrar en el frontend.
 * Esta clase encapsula toda la información relevante que el frontend necesita
 * después de un registro o login exitoso, incluyendo los tokens JWT y los datos
 * del usuario, facilitando la gestión de la sesión en el cliente. El uso
 * de @Builder permite construir objetos de respuesta de manera fluida y clara
 * en el AuthController.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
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