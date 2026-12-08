package ar.com.segurosargentinos.cotizador;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
class CotizadorApplicationTests {

    /** E1-1: el contexto arranca con PostgreSQL (Testcontainers) y Flyway aplicado. */
    @Test
    void contextLoads_E1_1() {
    }
}
