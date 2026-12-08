package ar.com.segurosargentinos.cotizador.catalogo.repository;

import ar.com.segurosargentinos.cotizador.catalogo.domain.Opcion;
import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanCobertura;
import ar.com.segurosargentinos.cotizador.catalogo.domain.Uso;
import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanTarifa;
import ar.com.segurosargentinos.cotizador.catalogo.domain.VersionDetalle;
import ar.com.segurosargentinos.cotizador.pricing.Tramo;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogoRepository {

    private final JdbcClient jdbc;

    public CatalogoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Opcion> marcas(String tipo, int anio) {
        return jdbc.sql("""
                SELECT m.id, m.nombre FROM marca m
                WHERE m.tipo_vehiculo = :tipo
                  AND EXISTS (SELECT 1 FROM modelo mo WHERE mo.marca_id = m.id AND mo.disponible_desde <= :anio)
                ORDER BY m.id
                """)
            .param("tipo", tipo).param("anio", anio)
            .query((rs, i) -> new Opcion(rs.getLong("id"), rs.getString("nombre"))).list();
    }

    public List<Opcion> modelos(String tipo, int anio, long marcaId) {
        return jdbc.sql("""
                SELECT mo.id, mo.nombre FROM modelo mo JOIN marca m ON m.id = mo.marca_id
                WHERE m.tipo_vehiculo = :tipo AND mo.marca_id = :marcaId AND mo.disponible_desde <= :anio
                ORDER BY mo.id
                """)
            .param("tipo", tipo).param("anio", anio).param("marcaId", marcaId)
            .query((rs, i) -> new Opcion(rs.getLong("id"), rs.getString("nombre"))).list();
    }

    public boolean existeModelo(long modeloId) {
        return jdbc.sql("SELECT COUNT(*) FROM modelo WHERE id = :id").param("id", modeloId)
            .query(Long.class).single() > 0;
    }

    public List<Opcion> versiones(long modeloId) {
        return jdbc.sql("SELECT id, nombre FROM version WHERE modelo_id = :id ORDER BY id")
            .param("id", modeloId)
            .query((rs, i) -> new Opcion(rs.getLong("id"), rs.getString("nombre"))).list();
    }

    public java.util.Optional<ar.com.segurosargentinos.cotizador.catalogo.domain.VersionValuable> versionValuable(
            long versionId) {
        return jdbc.sql("""
                SELECT v.valor_0km, mo.disponible_desde FROM version v
                JOIN modelo mo ON mo.id = v.modelo_id WHERE v.id = :id
                """)
            .param("id", versionId)
            .query((rs, i) -> new ar.com.segurosargentinos.cotizador.catalogo.domain.VersionValuable(
                rs.getBigDecimal("valor_0km"), rs.getInt("disponible_desde"))).optional();
    }

    public java.util.Optional<VersionDetalle> versionDetalle(long versionId) {
        return jdbc.sql("""
                SELECT v.id, ma.tipo_vehiculo, ma.nombre AS marca, mo.nombre AS modelo, v.nombre AS version,
                       v.valor_0km, mo.disponible_desde
                FROM version v JOIN modelo mo ON mo.id = v.modelo_id JOIN marca ma ON ma.id = mo.marca_id
                WHERE v.id = :id
                """)
            .param("id", versionId)
            .query((rs, i) -> new VersionDetalle(rs.getLong("id"), rs.getString("tipo_vehiculo"),
                rs.getString("marca"), rs.getString("modelo"), rs.getString("version"),
                rs.getBigDecimal("valor_0km"), rs.getInt("disponible_desde"))).optional();
    }

    public boolean usoPermitido(String tipo, String uso) {
        return jdbc.sql("SELECT COUNT(*) FROM uso_permitido WHERE tipo_vehiculo = :tipo AND tipo_uso_codigo = :uso")
            .param("tipo", tipo).param("uso", uso).query(Long.class).single() > 0;
    }

    public java.util.Optional<BigDecimal> factorUso(String codigo) {
        return jdbc.sql("SELECT factor FROM tipo_uso WHERE codigo = :codigo").param("codigo", codigo)
            .query(BigDecimal.class).optional();
    }

    public java.util.Optional<BigDecimal> factorZona(String zona) {
        return jdbc.sql("SELECT factor FROM zona WHERE codigo = :codigo").param("codigo", zona)
            .query(BigDecimal.class).optional();
    }

    public java.util.Optional<PlanTarifa> plan(String codigo) {
        return jdbc.sql("SELECT codigo, nombre, tasa_mensual FROM plan WHERE codigo = :codigo")
            .param("codigo", codigo)
            .query((rs, i) -> new PlanTarifa(rs.getString("codigo"), rs.getString("nombre"),
                rs.getBigDecimal("tasa_mensual"))).optional();
    }

    public List<Tramo> tramosAntiguedad() {
        return tramos("tramo_antiguedad");
    }

    public List<Tramo> tramosEdad() {
        return tramos("tramo_edad");
    }

    private List<Tramo> tramos(String tabla) {
        // El nombre de tabla es una constante interna, nunca viene del cliente.
        return jdbc.sql("SELECT desde, hasta, factor FROM " + tabla + " ORDER BY desde")
            .query((rs, i) -> new Tramo(rs.getInt("desde"), (Integer) rs.getObject("hasta"),
                rs.getBigDecimal("factor"))).list();
    }

    public List<Uso> usosPermitidos(String tipo) {
        return jdbc.sql("""
                SELECT u.codigo, u.nombre FROM tipo_uso u
                JOIN uso_permitido p ON p.tipo_uso_codigo = u.codigo
                WHERE p.tipo_vehiculo = :tipo
                """)
            .param("tipo", tipo)
            .query((rs, i) -> new Uso(rs.getString("codigo"), rs.getString("nombre"))).list();
    }

    public List<PlanCobertura> planes() {
        return jdbc.sql("SELECT codigo, nombre, descripcion FROM plan")
            .query((rs, i) -> new PlanCobertura(rs.getString("codigo"), rs.getString("nombre"),
                rs.getString("descripcion"), coberturasDe(rs.getString("codigo")))).list();
    }

    /** P5: las 7 coberturas en orden; incluida = existe fila en plan_cobertura. */
    private List<PlanCobertura.CoberturaPlan> coberturasDe(String planCodigo) {
        return jdbc.sql("""
                SELECT c.codigo, c.nombre, c.descripcion,
                       EXISTS (SELECT 1 FROM plan_cobertura pc
                               WHERE pc.plan_codigo = :plan AND pc.cobertura_codigo = c.codigo) AS incluida
                FROM cobertura c ORDER BY c.orden
                """)
            .param("plan", planCodigo)
            .query((rs, i) -> new PlanCobertura.CoberturaPlan(rs.getString("codigo"), rs.getString("nombre"),
                rs.getString("descripcion"), rs.getBoolean("incluida"))).list();
    }
}
