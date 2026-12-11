package ar.com.segurosargentinos.cotizador.auth.repository;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** UX8: tokens revocados por cierre de sesion (modelo-de-datos, sesion_revocada). */
@Repository
public class SesionRevocadaRepository {

    private final JdbcClient jdbc;

    public SesionRevocadaRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void revocar(String jti, Instant vence) {
        jdbc.sql("INSERT INTO sesion_revocada (jti, vence) VALUES (:jti, :vence) ON CONFLICT (jti) DO NOTHING")
            .param("jti", jti)
            .param("vence", OffsetDateTime.ofInstant(vence, ZoneOffset.UTC))
            .update();
    }

    public boolean estaRevocada(String jti) {
        return jdbc.sql("SELECT COUNT(*) FROM sesion_revocada WHERE jti = :jti")
            .param("jti", jti)
            .query(Long.class)
            .single() > 0;
    }

    /** Borra las filas de tokens que ya vencieron: ya no hace falta recordarlas. */
    public void purgarVencidas(Instant ahora) {
        jdbc.sql("DELETE FROM sesion_revocada WHERE vence < :ahora")
            .param("ahora", OffsetDateTime.ofInstant(ahora, ZoneOffset.UTC))
            .update();
    }
}
