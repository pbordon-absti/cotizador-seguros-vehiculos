package ar.com.segurosargentinos.cotizador;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
class DatosInicialesTest {

    @Autowired
    private JdbcTemplate jdbc;

    private long count(String sql) {
        Long n = jdbc.queryForObject(sql, Long.class);
        return n == null ? 0 : n;
    }

    /** CA-DAT-01: cantidades de filas de la carga inicial (y valores de zonas, planes, usos y parametros). */
    @Test
    void seedsExpectedRowCounts() {
        assertThat(count("SELECT COUNT(*) FROM productor")).isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM cliente")).isEqualTo(6);
        assertThat(count("SELECT COUNT(*) FROM cliente WHERE tipo_documento = 'DNI'")).isEqualTo(4);
        assertThat(count("SELECT COUNT(*) FROM cliente WHERE tipo_documento = 'CUIT'")).isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM zona")).isEqualTo(7);
        assertThat(count("SELECT COUNT(*) FROM ubicacion")).isEqualTo(10);
        assertThat(count("SELECT COUNT(*) FROM tipo_uso")).isEqualTo(7);
        assertThat(count("SELECT COUNT(*) FROM plan")).isEqualTo(3);
        assertThat(count("SELECT COUNT(*) FROM marca")).isEqualTo(12);
        assertThat(count("SELECT COUNT(*) FROM modelo")).isEqualTo(24);
        assertThat(count("SELECT COUNT(*) FROM version")).isEqualTo(48);

        // factores de zona
        Map<String, BigDecimal> zonas = new java.util.HashMap<>();
        jdbc.query("SELECT codigo, factor FROM zona",
                rs -> { zonas.put(rs.getString(1), rs.getBigDecimal(2)); });
        assertThat(zonas).hasSize(7);
        assertThat(zonas.get("ZONA_1")).isEqualByComparingTo("1.20");
        assertThat(zonas.get("ZONA_2")).isEqualByComparingTo("1.15");
        assertThat(zonas.get("ZONA_3")).isEqualByComparingTo("1.10");
        assertThat(zonas.get("ZONA_4")).isEqualByComparingTo("1.05");
        assertThat(zonas.get("ZONA_5")).isEqualByComparingTo("1.10");
        assertThat(zonas.get("ZONA_6")).isEqualByComparingTo("1.00");
        assertThat(zonas.get("ZONA_7")).isEqualByComparingTo("0.95");

        // factores de uso
        Map<String, BigDecimal> usos = new java.util.HashMap<>();
        jdbc.query("SELECT codigo, factor FROM tipo_uso",
                rs -> { usos.put(rs.getString(1), rs.getBigDecimal(2)); });
        assertThat(usos.get("PARTICULAR")).isEqualByComparingTo("1.00");
        assertThat(usos.get("AGRICOLA")).isEqualByComparingTo("1.05");
        assertThat(usos.get("COMERCIAL")).isEqualByComparingTo("1.10");
        assertThat(usos.get("TRANSPORTE_CARGA")).isEqualByComparingTo("1.25");
        assertThat(usos.get("DELIVERY")).isEqualByComparingTo("1.30");
        assertThat(usos.get("TRANSPORTE_PASAJEROS")).isEqualByComparingTo("1.35");
        assertThat(usos.get("TAXI_REMIS")).isEqualByComparingTo("1.40");

        // tasas de plan
        Map<String, BigDecimal> planes = new java.util.HashMap<>();
        jdbc.query("SELECT codigo, tasa_mensual FROM plan",
                rs -> { planes.put(rs.getString(1), rs.getBigDecimal(2)); });
        assertThat(planes.get("RC")).isEqualByComparingTo("0.0010");
        assertThat(planes.get("TERCEROS_COMPLETO")).isEqualByComparingTo("0.0025");
        assertThat(planes.get("TODO_RIESGO")).isEqualByComparingTo("0.0045");

        // parametros
        Map<String, String> params = new java.util.HashMap<>();
        jdbc.query("SELECT clave, valor FROM parametro",
                rs -> { params.put(rs.getString(1), rs.getString(2)); });
        assertThat(params).hasSize(12);
        Map<String, String> esperados = Map.ofEntries(
                Map.entry("IMPUESTO_PCT", "0.21"),
                Map.entry("VIGENCIA_COTIZACION_DIAS", "15"),
                Map.entry("INICIO_MAX_DIAS", "30"),
                Map.entry("EDAD_MINIMA", "18"),
                Map.entry("SESION_HORAS", "8"),
                Map.entry("ANIO_MINIMO", "2010"),
                Map.entry("DEPRECIACION_ANUAL", "0.05"),
                Map.entry("PISO_VALUACION", "0.30"),
                Map.entry("SUMA_MIN_PCT", "0.80"),
                Map.entry("SUMA_MAX_PCT", "1.20"),
                Map.entry("PAGINA_TAMANIO_DEFECTO", "20"),
                Map.entry("PAGINA_TAMANIO_MAX", "100"));
        esperados.forEach((k, v) ->
                assertThat(new BigDecimal(params.get(k))).as(k).isEqualByComparingTo(v));
    }

    /** CA-DAT-02: las contrasenas de demo se guardan con hash BCrypt, nunca en claro. */
    @Test
    void storesPasswordsHashed() {
        List<String> hashes = jdbc.queryForList(
                "SELECT password_hash FROM productor WHERE email = 'ana.torres@aseguradora.test'", String.class);
        assertThat(hashes).hasSize(1);
        String hash = hashes.get(0);
        assertThat(hash).startsWith("$2");
        assertThat(hash).isNotEqualTo("Demo2026!");
        assertThat(new BCryptPasswordEncoder().matches("Demo2026!", hash)).isTrue();
    }

    /** CA-DAT-03: el valor 0 km de cada version Full es exactamente el de la Base por 1,15. */
    @Test
    void fullVersionIsBasePlus15Percent() {
        List<Map<String, Object>> pares = jdbc.queryForList(
                "SELECT b.modelo_id, b.valor_0km AS base, f.valor_0km AS full "
                        + "FROM version b JOIN version f ON f.modelo_id = b.modelo_id "
                        + "WHERE b.nombre = 'Base' AND f.nombre = 'Full' ORDER BY b.modelo_id");
        assertThat(pares).hasSize(24);
        for (Map<String, Object> p : pares) {
            BigDecimal base = (BigDecimal) p.get("base");
            BigDecimal full = (BigDecimal) p.get("full");
            assertThat(full).as("modelo " + p.get("modelo_id"))
                    .isEqualByComparingTo(base.multiply(new BigDecimal("1.15")));
        }
        BigDecimal gol = jdbc.queryForObject("SELECT valor_0km FROM version WHERE id = 32", BigDecimal.class);
        assertThat(gol).isEqualByComparingTo("20700000");
        BigDecimal golBase = jdbc.queryForObject("SELECT valor_0km FROM version WHERE id = 31", BigDecimal.class);
        assertThat(golBase).isEqualByComparingTo("18000000");
        // ids fijos: version = modelo x 10 + 1 / + 2
        assertThat(count("SELECT COUNT(*) FROM version WHERE nombre = 'Base' AND id = modelo_id * 10 + 1"))
                .isEqualTo(24);
        assertThat(count("SELECT COUNT(*) FROM version WHERE nombre = 'Full' AND id = modelo_id * 10 + 2"))
                .isEqualTo(24);
    }

    /** CA-DAT-04: anio desde el cual se cotiza cada modelo. */
    @Test
    void seedsAvailableFromYears() {
        Map<String, Integer> desde = new java.util.HashMap<>();
        jdbc.query("SELECT nombre, disponible_desde FROM modelo",
                rs -> { desde.put(rs.getString(1), rs.getInt(2)); });
        assertThat(desde).hasSize(24);
        assertThat(desde.get("Polo")).isEqualTo(2018);
        assertThat(desde.get("Cronos")).isEqualTo(2018);
        assertThat(desde.get("Maverick")).isEqualTo(2022);
        assertThat(desde.entrySet().stream().filter(e -> e.getValue() == 2010).count()).isEqualTo(21);
    }

    /** CA-DAT-05 (C7): zona de cada cliente de demo, a traves de su ubicacion. */
    @Test
    void seedsClientZones_C7() {
        Map<String, String> zonas = new java.util.HashMap<>();
        jdbc.query("SELECT COALESCE(c.nombre, c.razon_social), u.zona_codigo "
                        + "FROM cliente c JOIN ubicacion u ON u.id = c.ubicacion_id",
                rs -> { zonas.put(rs.getString(1), rs.getString(2)); });
        assertThat(zonas).containsOnly(
                Map.entry("Lucía", "ZONA_1"),
                Map.entry("Martín", "ZONA_2"),
                Map.entry("Carolina", "ZONA_4"),
                Map.entry("Jorge", "ZONA_7"),
                Map.entry("Transportes del Litoral S.A.", "ZONA_5"),
                Map.entry("Agro Pampa S.R.L.", "ZONA_3"));
    }

    /** CA-DAT-06 (V5): la matriz uso x tipo de vehiculo es exactamente la de datos-iniciales.md. */
    @Test
    void seedsAllowedUses_V5() {
        Set<String> esperado = new HashSet<>(List.of(
                "AUTO|PARTICULAR", "MOTO|PARTICULAR", "CAMIONETA|PARTICULAR", "CAMION|PARTICULAR",
                "CAMIONETA|AGRICOLA", "CAMION|AGRICOLA",
                "AUTO|COMERCIAL", "MOTO|COMERCIAL", "CAMIONETA|COMERCIAL", "CAMION|COMERCIAL",
                "CAMIONETA|TRANSPORTE_CARGA", "CAMION|TRANSPORTE_CARGA",
                "AUTO|DELIVERY", "MOTO|DELIVERY", "CAMIONETA|DELIVERY",
                "CAMION|TRANSPORTE_PASAJEROS",
                "AUTO|TAXI_REMIS"));
        Set<String> real = new HashSet<>(jdbc.queryForList(
                "SELECT tipo_vehiculo || '|' || tipo_uso_codigo FROM uso_permitido", String.class));
        assertThat(count("SELECT COUNT(*) FROM uso_permitido")).isEqualTo(17);
        assertThat(real).isEqualTo(esperado);
    }

    /** CA-DAT-07: tramos de antiguedad y de edad sin huecos ni solapes. */
    @Test
    void bracketsHaveNoGapsNorOverlaps() {
        verificarTramos("tramo_antiguedad", 0);
        verificarTramos("tramo_edad", 18);

        assertThat(jdbc.queryForList("SELECT factor FROM tramo_antiguedad ORDER BY desde", BigDecimal.class))
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactly(new BigDecimal("1.00"), new BigDecimal("1.05"),
                        new BigDecimal("1.10"), new BigDecimal("1.20"));
        assertThat(jdbc.queryForList("SELECT factor FROM tramo_edad ORDER BY desde", BigDecimal.class))
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactly(new BigDecimal("1.30"), new BigDecimal("1.15"), new BigDecimal("1.00"),
                        new BigDecimal("1.05"), new BigDecimal("1.15"));
    }

    private void verificarTramos(String tabla, int primerDesde) {
        List<Map<String, Object>> filas = jdbc.queryForList(
                "SELECT desde, hasta FROM " + tabla + " ORDER BY desde");
        assertThat(filas).isNotEmpty();
        assertThat(((Number) filas.get(0).get("desde")).intValue()).as(tabla + " empieza").isEqualTo(primerDesde);
        assertThat(filas.get(filas.size() - 1).get("hasta")).as(tabla + " termina sin tope").isNull();
        for (int i = 1; i < filas.size(); i++) {
            Object hastaPrevio = filas.get(i - 1).get("hasta");
            assertThat(hastaPrevio).as(tabla + " tope intermedio").isNotNull();
            assertThat(((Number) filas.get(i).get("desde")).intValue())
                    .as(tabla + " fila " + i)
                    .isEqualTo(((Number) hastaPrevio).intValue() + 1);
        }
    }
}
