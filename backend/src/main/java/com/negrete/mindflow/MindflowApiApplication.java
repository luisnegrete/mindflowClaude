package com.negrete.mindflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punto de entrada de MindFlow API.
 *
 * @SpringBootApplication combina tres anotaciones:
 *                        - @Configuration → fuente de beans de configuración
 *                        - @EnableAutoConfiguration → Spring Boot configura
 *                        automáticamente
 *                        todo lo que detecta en el classpath
 *                        (JPA, Security, Redis, Flyway, etc.)
 *                        - @ComponentScan → escanea com.negrete.mindflow y
 *                        subpaquetes
 *                        buscando @Component, @Service, @Repository,
 * @Controller
 *             El método main() arranca la aplicación Spring Boot, que a su vez
 *             inicia el
 *             servidor web embebido (Tomcat) y carga el contexto de Spring con
 *             todos los
 *             beans definidos en la aplicación.
 *             Este es el punto de partida para toda la aplicación, y desde aquí
 *             se configuran y lanzan todos los componentes necesarios para que
 *             la API funcione.
 * @EnableScheduling habilita la capacidad de programar tareas con @Scheduled,
 *                   lo que se utiliza para el proceso de vencimiento de tareas.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@SpringBootApplication
@EnableScheduling
public class MindflowApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MindflowApiApplication.class, args);
    }
}
