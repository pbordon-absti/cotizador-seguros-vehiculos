package ar.com.segurosargentinos.cotizador.testsupport;

import ar.com.segurosargentinos.cotizador.TestcontainersConfig;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Test de API: PostgreSQL real, MockMvc y reloj fijo (F-0). Comparte un solo contexto entre clases. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, TestClockConfig.class})
public @interface ApiTest {
}
