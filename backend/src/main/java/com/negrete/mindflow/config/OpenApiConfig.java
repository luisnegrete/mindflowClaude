package com.negrete.mindflow.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI / Swagger UI.
 * Define el esquema de seguridad JWT para que Swagger permita
 * autenticarse y probar endpoints protegidos directamente desde la UI.
 *
 * Acceso: http://localhost:8080/swagger-ui.html
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Configuration
@OpenAPIDefinition(info = @Info(title = "MindFlow API", version = "1.0", description = "Sistema de Soporte Cognitivo — API REST completa. "
        +
        "Autentícate con /auth/login, copia el accessToken y " +
        "pégalo en el botón Authorize (esquema Bearer).", contact = @Contact(name = "José Luis Negrete")), security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT", description = "Introduce el accessToken obtenido de POST /api/v1/auth/login")
public class OpenApiConfig {
}
