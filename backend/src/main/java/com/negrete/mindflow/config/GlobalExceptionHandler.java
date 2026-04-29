package com.negrete.mindflow.config;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Manejo global de excepciones para la API REST.
 * Captura errores comunes como validaciones fallidas, entidades no encontradas
 * y violaciones de reglas de negocio, y devuelve respuestas estructuradas con
 * detalles claros para el cliente.
 * Utiliza el formato Problem Detail (RFC 7807) para estandarizar las respuestas
 * de error.
 * - MethodArgumentNotValidException: Captura errores de validación de campos
 * (e.g., @NotBlank, @Size) y devuelve un mensaje detallado de qué campos
 * fallaron.
 * - EntityNotFoundException: Captura casos donde una entidad (e.g., Tarea) no
 * se encuentra o el usuario no tiene permisos, devolviendo un 404 Not Found con
 * un mensaje descriptivo.
 * - IllegalStateException: Captura violaciones de reglas de negocio (e.g.,
 * transición de estado inválida, tarea completada inmutable, límite de tareas
 * NN) y devuelve un 409 Conflict con un mensaje que explica la violación.
 * 
 * Cada método de manejo de excepciones construye un ProblemDetail con el estado
 * HTTP adecuado, un título descriptivo y un detalle que explica el error
 * específico, facilitando la comprensión del problema por parte del cliente.
 * * Este enfoque centralizado para el manejo de excepciones mejora la
 * mantenibilidad del código y proporciona una experiencia de API más
 * consistente y amigable para los desarrolladores que consumen la API.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Credenciales incorrectas en login
    @ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
    public ProblemDetail handleBadCredentials(RuntimeException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        pd.setTitle("Unauthorized");
        return pd;
    }

    // Validaciones de Bean Validation (@NotBlank, @Size, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        pd.setTitle("Validation Error");
        return pd;
    }

    // Tarea no encontrada o sin permisos
    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Not Found");
        return pd;
    }

    // Parámetros inválidos (e.g., targetDate fuera del rango de la semana)
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Invalid Argument");
        return pd;
    }

    // Transición de estado inválida, tarea completada inmutable, límite NN
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleIllegalState(IllegalStateException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Business Rule Violation");
        return pd;
    }

    // Violaciones de regla de negocio disparadas por triggers de BD (e.g. MINDFLOW_NN_LIMIT)
    @ExceptionHandler(DataAccessException.class)
    public ProblemDetail handleDataAccess(DataAccessException ex) {
        String cause = ex.getMostSpecificCause().getMessage();
        if (cause != null && cause.contains("MINDFLOW_NN_LIMIT")) {
            ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                    "Máximo 3 No Negociables alcanzado para el día.");
            pd.setTitle("Business Rule Violation");
            return pd;
        }
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error inesperado de base de datos.");
        pd.setTitle("Database Error");
        return pd;
    }
}