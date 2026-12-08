package ar.com.segurosargentinos.cotizador.common;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Lectura de las constantes de negocio de la tabla {@code parametro} (no se hardcodean). */
@Repository
public class ParametroRepository {

    private final JdbcClient jdbc;

    public ParametroRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public int getInt(String clave) {
        String valor = jdbc.sql("SELECT valor FROM parametro WHERE clave = :clave")
            .param("clave", clave)
            .query(String.class)
            .optional()
            .orElseThrow(() -> new IllegalStateException("Falta el parametro " + clave));
        return Integer.parseInt(valor.trim());
    }
}
