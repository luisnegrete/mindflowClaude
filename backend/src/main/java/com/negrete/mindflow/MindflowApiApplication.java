package com.negrete.mindflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de MindFlow API.
 *
 * @SpringBootApplication combina tres anotaciones:
 *   - @Configuration       → fuente de beans de configuración
 *   - @EnableAutoConfiguration → Spring Boot configura automáticamente
 *                               todo lo que detecta en el classpath
 *                               (JPA, Security, Redis, Flyway, etc.)
 *   - @ComponentScan       → escanea com.negrete.mindflow y subpaquetes
 *                               buscando @Component, @Service, @Repository,
 *                               @Controller
 */
@SpringBootApplication
public class MindflowApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MindflowApiApplication.class, args);
    }
}
