package com.negrete.mindflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Test de arranque del contexto Spring.
 *
 * Verifica que toda la configuración (DataSource, JPA, Redis, Security)
 * cargue sin errores al iniciar la aplicación.
 *
 * Si este test falla, hay un problema de configuración (variables de
 * entorno faltantes, BD inalcanzable, bean mal definido, etc.).
 *
 * @SpringBootTest carga el contexto completo de la aplicación.
 *                 @ActiveProfiles("test") cargará application-test.yml cuando
 *                 lo creemos
 *                 en S4 para correr tests sin depender de la BD real.
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@SpringBootTest
@ActiveProfiles("test")
class MindflowApiApplicationTests {

    @Test
    void contextLoads() {
        // Si el contexto de Spring arranca sin lanzar excepción,
        // este test pasa. Es el "smoke test" más básico del proyecto.
    }
}
