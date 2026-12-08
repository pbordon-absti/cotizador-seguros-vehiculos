package ar.com.segurosargentinos.cotizador.cotizacion.repository;

import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanTarifa;
import ar.com.segurosargentinos.cotizador.catalogo.domain.VersionDetalle;
import ar.com.segurosargentinos.cotizador.cliente.domain.Cliente;
import ar.com.segurosargentinos.cotizador.cliente.domain.Ubicacion;
import ar.com.segurosargentinos.cotizador.cliente.domain.ClienteConEdad;
import ar.com.segurosargentinos.cotizador.common.ClockConfig;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.CotizacionDetalle;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResultadoCalculo;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResumenCotizacion;
import ar.com.segurosargentinos.cotizador.pricing.CalculadoraPrima;
import ar.com.segurosargentinos.cotizador.pricing.Prima;
import ar.com.segurosargentinos.cotizador.pricing.Valuacion;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Tabla {@code cotizacion} (modelo-de-datos.md 2). Inmutable (Q4): despues del insert solo cambia {@code estado}.
 * Toda lectura filtra por el productor del token (Q5). La tabla {@code poliza} solo se lee (la escribe el modulo
 * poliza).
 */
@Repository
public class CotizacionRepository {

    private static final String SELECT_DETALLE = """
        SELECT c.id, c.numero, c.estado, c.creada_en, c.vence_el, c.anio_fabricacion, c.tipo_uso_codigo, c.patente,
               c.valor_0km, c.antiguedad, c.edad_cliente, c.suma_sugerida, c.suma_minima, c.suma_maxima,
               c.suma_asegurada, c.tasa_plan, c.factor_geografico, c.factor_uso, c.factor_antiguedad, c.factor_edad,
               c.porcentaje_impuesto, c.prima_mensual, c.impuestos, c.total_mensual,
               cl.id AS cliente_id, cl.tipo_documento, cl.numero_documento, cl.nombre, cl.apellido, cl.razon_social,
               cl.fecha_nacimiento, cl.email, cl.telefono, cl.domicilio, cl.codigo_postal,
               u.localidad, u.provincia, u.zona_codigo,
               v.id AS version_id, v.nombre AS version, mo.nombre AS modelo, mo.disponible_desde,
               ma.tipo_vehiculo, ma.nombre AS marca,
               p.codigo AS plan_codigo, p.nombre AS plan_nombre,
               pol.id AS poliza_id, pol.numero AS poliza_numero
        FROM cotizacion c
        JOIN cliente cl ON cl.id = c.cliente_id
        JOIN ubicacion u ON u.id = cl.ubicacion_id
        JOIN version v ON v.id = c.version_id
        JOIN modelo mo ON mo.id = v.modelo_id
        JOIN marca ma ON ma.id = mo.marca_id
        JOIN plan p ON p.codigo = c.plan_codigo
        LEFT JOIN poliza pol ON pol.cotizacion_id = c.id
        """;

    private final JdbcClient jdbc;

    public CotizacionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Q2, Q6: inserta con todos los valores usados en el calculo y el productor del token. Devuelve el id. */
    public long insertar(String numero, long productorId, ResultadoCalculo r, String estado,
                         OffsetDateTime creadaEn, LocalDate venceEl) {
        List<ar.com.segurosargentinos.cotizador.pricing.LineaDesglose> d = r.prima().desglose();
        return jdbc.sql("""
                INSERT INTO cotizacion (numero, productor_id, cliente_id, version_id, anio_fabricacion,
                    tipo_uso_codigo, patente, plan_codigo, valor_0km, antiguedad, edad_cliente,
                    suma_sugerida, suma_minima, suma_maxima, suma_asegurada, tasa_plan,
                    factor_geografico, factor_uso, factor_antiguedad, factor_edad, porcentaje_impuesto,
                    prima_mensual, impuestos, total_mensual, estado, creada_en, vence_el)
                VALUES (:numero, :productor, :cliente, :version, :anio, :uso, :patente, :plan, :valor0km,
                    :antiguedad, :edad, :sugerida, :minima, :maxima, :suma, :tasa,
                    :fGeo, :fUso, :fAntiguedad, :fEdad, :impuestoPct, :prima, :impuestos, :total,
                    :estado, :creadaEn, :venceEl)
                RETURNING id
                """)
            .param("numero", numero)
            .param("productor", productorId)
            .param("cliente", r.cliente().cliente().id())
            .param("version", r.version().id())
            .param("anio", r.anioFabricacion())
            .param("uso", r.tipoUso())
            .param("patente", r.patente())
            .param("plan", r.plan().codigo())
            .param("valor0km", r.valuacion().valor0km())
            .param("antiguedad", r.valuacion().antiguedad())
            .param("edad", r.cliente().edad())
            .param("sugerida", r.valuacion().sugerida())
            .param("minima", r.valuacion().minima())
            .param("maxima", r.valuacion().maxima())
            .param("suma", r.sumaAsegurada())
            .param("tasa", r.plan().tasaMensual())
            // el desglose de pricing va en este orden: base, geografico, uso, antiguedad, edad
            .param("fGeo", d.get(1).factor())
            .param("fUso", d.get(2).factor())
            .param("fAntiguedad", d.get(3).factor())
            .param("fEdad", d.get(4).factor())
            .param("impuestoPct", r.porcentajeImpuesto())
            .param("prima", r.prima().primaMensual())
            .param("impuestos", r.prima().impuestos())
            .param("total", r.prima().totalMensual())
            .param("estado", estado)
            .param("creadaEn", creadaEn)
            .param("venceEl", venceEl)
            .query(Long.class).single();
    }

    /** Q5: por id y productor; ajena e inexistente son lo mismo (vacio). */
    public Optional<CotizacionDetalle> buscar(long id, long productorId) {
        return jdbc.sql(SELECT_DETALLE + " WHERE c.id = :id AND c.productor_id = :productor")
            .param("id", id).param("productor", productorId)
            .query((rs, i) -> detalle(rs)).optional();
    }

    /** Aplica el vencimiento a una cotizacion. Devuelve 0 si ya no estaba CALCULATED (p. ej. se emitio justo). */
    public int marcarVencida(long id) {
        return jdbc.sql("UPDATE cotizacion SET estado = 'EXPIRED' WHERE id = :id AND estado = 'CALCULATED'")
            .param("id", id).update();
    }

    /** Relev. #37: vence TODAS las cotizaciones vencidas del productor (no solo las de la pagina pedida). */
    public int marcarVencidasDelProductor(long productorId, LocalDate hoy) {
        return jdbc.sql("""
                UPDATE cotizacion SET estado = 'EXPIRED'
                WHERE productor_id = :productor AND estado = 'CALCULATED' AND vence_el < :hoy
                """)
            .param("productor", productorId).param("hoy", hoy).update();
    }

    public long contar(long productorId) {
        return jdbc.sql("SELECT COUNT(*) FROM cotizacion WHERE productor_id = :productor")
            .param("productor", productorId).query(Long.class).single();
    }

    /** Orden fijo: creada_en descendente, desempate por id descendente. */
    public List<ResumenCotizacion> listar(long productorId, int size, long offset) {
        return jdbc.sql("""
                SELECT c.id, c.numero, c.creada_en,
                       CASE WHEN cl.tipo_documento = 'CUIT' THEN cl.razon_social
                            ELSE cl.nombre || ' ' || cl.apellido END AS cliente,
                       ma.tipo_vehiculo, ma.nombre AS marca, mo.nombre AS modelo, p.nombre AS plan,
                       c.total_mensual, c.estado
                FROM cotizacion c
                JOIN cliente cl ON cl.id = c.cliente_id
                JOIN version v ON v.id = c.version_id
                JOIN modelo mo ON mo.id = v.modelo_id
                JOIN marca ma ON ma.id = mo.marca_id
                JOIN plan p ON p.codigo = c.plan_codigo
                WHERE c.productor_id = :productor
                ORDER BY c.creada_en DESC, c.id DESC
                LIMIT :size OFFSET :offset
                """)
            .param("productor", productorId).param("size", size).param("offset", offset)
            .query((rs, i) -> new ResumenCotizacion(rs.getLong("id"), rs.getString("numero"),
                enZona(rs.getObject("creada_en", OffsetDateTime.class)), rs.getString("cliente"),
                rs.getString("tipo_vehiculo"), rs.getString("marca"), rs.getString("modelo"),
                rs.getString("plan"), rs.getBigDecimal("total_mensual"), rs.getString("estado")))
            .list();
    }

    private static OffsetDateTime enZona(OffsetDateTime t) {
        return t.atZoneSameInstant(ClockConfig.ZONA).toOffsetDateTime();
    }

    /** Reconstruye lo guardado (Q2): usa los valores de la fila, nunca las tarifas de hoy. */
    private static CotizacionDetalle detalle(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getLong("cliente_id"), rs.getString("tipo_documento"),
            rs.getString("numero_documento"), rs.getString("nombre"), rs.getString("apellido"),
            rs.getString("razon_social"), rs.getObject("fecha_nacimiento", LocalDate.class),
            rs.getString("email"), rs.getString("telefono"), rs.getString("domicilio"),
            rs.getString("codigo_postal"),
            new Ubicacion(rs.getString("localidad"), rs.getString("provincia"), rs.getString("zona_codigo")));
        ClienteConEdad conEdad = new ClienteConEdad(cliente, (Integer) rs.getObject("edad_cliente"));
        VersionDetalle version = new VersionDetalle(rs.getLong("version_id"), rs.getString("tipo_vehiculo"),
            rs.getString("marca"), rs.getString("modelo"), rs.getString("version"),
            rs.getBigDecimal("valor_0km"), rs.getInt("disponible_desde"));
        PlanTarifa plan = new PlanTarifa(rs.getString("plan_codigo"), rs.getString("plan_nombre"),
            rs.getBigDecimal("tasa_plan"));
        BigDecimal suma = rs.getBigDecimal("suma_asegurada");
        BigDecimal impuestoPct = rs.getBigDecimal("porcentaje_impuesto");
        Valuacion valuacion = new Valuacion(rs.getBigDecimal("valor_0km"), rs.getInt("antiguedad"),
            rs.getBigDecimal("suma_sugerida"), rs.getBigDecimal("suma_minima"), rs.getBigDecimal("suma_maxima"));
        // El desglose se arma con los factores guardados (funcion pura de pricing); los tres importes oficiales
        // son los guardados.
        Prima recalculada = CalculadoraPrima.calcular(suma, plan.tasaMensual(), rs.getBigDecimal("factor_geografico"),
            rs.getBigDecimal("factor_uso"), rs.getBigDecimal("factor_antiguedad"), rs.getBigDecimal("factor_edad"),
            impuestoPct);
        Prima prima = new Prima(recalculada.desglose(), rs.getBigDecimal("prima_mensual"),
            rs.getBigDecimal("impuestos"), rs.getBigDecimal("total_mensual"));
        ResultadoCalculo resultado = new ResultadoCalculo(conEdad, version, rs.getInt("anio_fabricacion"),
            rs.getString("tipo_uso_codigo"), rs.getString("patente"), plan, suma, valuacion, prima, impuestoPct);
        return new CotizacionDetalle(rs.getLong("id"), rs.getString("numero"), rs.getString("estado"),
            enZona(rs.getObject("creada_en", OffsetDateTime.class)), rs.getObject("vence_el", LocalDate.class),
            resultado, (Long) rs.getObject("poliza_id"), rs.getString("poliza_numero"));
    }
}
