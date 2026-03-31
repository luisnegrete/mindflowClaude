package com.negrete.mindflow.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Cuerpo del request POST /api/v1/auth/login.
 * Contiene los campos necesarios para que un usuario existente pueda
 * autenticarse:
 * - email: el correo electrónico registrado del usuario (obligatorio, formato
 * válido).
 * - password: la contraseña del usuario (obligatoria).
 * Esta clase se utiliza en el AuthController para recibir y validar los datos
 * de login, asegurando que el email tenga un formato correcto y que ambos
 * campos estén presentes antes de intentar autenticar al usuario. El uso
 * de @Data de Lombok genera automáticamente getters, setters, equals, hashCode,
 * y toString, facilitando su uso en el controlador.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@Data
public class LoginRequest {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}