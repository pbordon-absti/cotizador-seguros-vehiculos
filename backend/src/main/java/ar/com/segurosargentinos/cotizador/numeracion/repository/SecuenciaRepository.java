package ar.com.segurosargentinos.cotizador.numeracion.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Tabla {@code secuencia (tipo, anio)}: un correlativo por tipo y por anio (backend.md 6, D-16). */
@Repository
public class SecuenciaRepository {

    private final JdbcClient jdbc;

    public SecuenciaRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * UPSERT atomico: el bloqueo de fila que toma evita repetidos con usuarios simultaneos. Debe ejecutarse dentro
     * de la transaccion del guardado: si esta falla, el incremento se revierte y no quedan huecos.
     */
    public int siguienteValor(String tipo, int anio) {
        return jdbc.sql("""
                INSERT INTO secuencia (tipo, anio, ultimo_valor) VALUES (:tipo, :anio, 1)
                ON CONFLICT (tipo, anio) DO UPDATE SET ultimo_valor = secuencia.ultimo_valor + 1
                RETURNING ultimo_valor
                """)
            .param("tipo", tipo).param("anio", anio)
            .query(Integer.class).single();
    }
}
