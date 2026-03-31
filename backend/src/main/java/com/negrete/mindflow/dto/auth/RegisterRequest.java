package com.negrete.mindflow.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Cuerpo del request POST /api/v1/auth/register.
 *
 * Las anotaciones de validación se activan con @Valid en el controller.
 * Si alguna falla, Spring devuelve 400 Bad Request automáticamente.
 * 
 * Campos:
 * - username: obligatorio, 3-50 caracteres.
 * - email: obligatorio, formato válido.
 * - password: obligatorio, mínimo 8 caracteres.
 * Esta clase se utiliza en el AuthController para recibir y validar los datos
 * de
 * registro, asegurando que el username tenga una longitud adecuada, el email
 * tenga un formato correcto y que la contraseña cumpla con el requisito de
 * longitud antes de intentar crear una nueva cuenta de usuario. El uso de @Data
 * de Lombok genera automáticamente getters, setters, equals, hashCode, y
 * toString, facilitando su uso en el controlador.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;
}