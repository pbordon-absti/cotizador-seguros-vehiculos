package ar.com.segurosargentinos.cotizador.poliza.repository;

import ar.com.segurosargentinos.cotizador.poliza.domain.CotizacionBloqueada;
import ar.com.segurosargentinos.cotizador.poliza.domain.FilaPoliza;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Tabla {@code poliza} (modelo-de-datos.md). De la cotizacion solo escribe el estado (EMITTED / EXPIRED); el resto
 * es inmutable (Q4). Toda lectura filtra por el productor (E10).
 */
@Repository
public class PolizaRepository {

    private final JdbcClient jdbc;

    public PolizaRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Backend.md 8 paso 1: por id y productor, con bloqueo de fila. Ajena e inexistente son vacio (Q5). */
    public Optional<CotizacionBloqueada> bloquearCotizacion(long id, long productorId) {
        return jdbc.sql("SELECT estado, vence_el FROM cotizacion WHERE id = :id AND productor_id = :productor "
                + "FOR UPDATE")
            .param("id", id).param("productor", productorId)
            .query((rs, i) -> new CotizacionBloqueada(rs.getString("estado"),
                rs.getObject("vence_el", LocalDate.class)))
            .optional();
    }

    public int marcarCotizacionVencida(long id) {
        return jdbc.sql("UPDATE cotizacion SET estado = 'EXPIRED' WHERE id = :id AND estado = 'CALCULATED'")
            .param("id", id).update();
    }

    public int marcarCotizacionEmitida(long id) {
        return jdbc.sql("UPDATE cotizacion SET estado = 'EMITTED' WHERE id = :id AND estado = 'CALCULATED'")
            .param("id", id).update();
    }

    public Optional<String> numeroDePolizaDeCotizacion(long cotizacionId) {
        return jdbc.sql("SELECT numero FROM poliza WHERE cotizacion_id = :id")
            .param("id", cotizacionId).query(String.class).optional();
    }

    /** E8: inserta la poliza ACTIVE. Devuelve el id. */
    public long insertar(String numero, long cotizacionId, LocalDate inicio, LocalDate fin,
                         OffsetDateTime emitidaEn) {
        return jdbc.sql("""
                INSERT INTO poliza (numero, cotizacion_id, fecha_inicio, fecha_fin, estado, emitida_en)
                VALUES (:numero, :cotizacion, :inicio, :fin, 'ACTIVE', :emitidaEn)
                RETURNING id
                """)
            .param("numero", numero).param("cotizacion", cotizacionId).param("inicio", inicio)
            .param("fin", fin).param("emitidaEn", emitidaEn)
            .query(Long.class).single();
    }

    /** E10: por id y productor de la cotizacion de origen. */
    public Optional<FilaPoliza> buscar(long id, long productorId) {
        return jdbc.sql("""
                SELECT p.id, p.numero, p.estado, p.fecha_inicio, p.fecha_fin, p.cotizacion_id
                FROM poliza p JOIN cotizacion c ON c.id = p.cotizacion_id
                WHERE p.id = :id AND c.productor_id = :productor
                """)
            .param("id", id).param("productor", productorId)
            .query((rs, i) -> new FilaPoliza(rs.getLong("id"), rs.getString("numero"), rs.getString("estado"),
                rs.getObject("fecha_inicio", LocalDate.class), rs.getObject("fecha_fin", LocalDate.class),
                rs.getLong("cotizacion_id")))
            .optional();
    }

    public int marcarVencida(long id) {
        return jdbc.sql("UPDATE poliza SET estado = 'EXPIRED' WHERE id = :id AND estado = 'ACTIVE'")
            .param("id", id).update();
    }
}
