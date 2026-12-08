package ar.com.segurosargentinos.cotizador.catalogo.repository;

import ar.com.segurosargentinos.cotizador.catalogo.domain.Opcion;
import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanCobertura;
import ar.com.segurosargentinos.cotizador.catalogo.domain.Uso;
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
                rs.getString("descripcion"))).list();
    }
}
