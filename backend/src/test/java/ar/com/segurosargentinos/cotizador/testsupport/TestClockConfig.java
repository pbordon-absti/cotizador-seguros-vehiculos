package ar.com.segurosargentinos.cotizador.testsupport;

import java.time.Instant;
import java.time.OffsetDateTime;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Fixture F-0: reloj fijo 2026-11-19T10:00:00-03:00, reemplaza al Clock de produccion. */
@TestConfiguration(proxyBeanMethods = false)
public class TestClockConfig {

    public static final Instant F0 = OffsetDateTime.parse("2026-11-19T10:00:00-03:00").toInstant();

    @Bean
    @Primary
    MutableClock testClock() {
        return new MutableClock(F0);
    }
}
