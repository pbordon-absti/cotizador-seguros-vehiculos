package ar.com.segurosargentinos.cotizador.cotizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import ar.com.segurosargentinos.cotizador.testsupport.MutableClock;
import ar.com.segurosargentinos.cotizador.testsupport.TestClockConfig;
import com.jayway.jsonpath.JsonPath;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Secciones 5 y 6 de criterios-de-aceptacion.md: POST /api/cotizaciones/calcular (HU-05). */
@ApiTest
class CalculoApiTest {

    static final String MSG_RANGO = "La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000";

    @Autowired
    MockMvc mvc;
    @Autowired
    MutableClock clock;
    @Autowired
    JdbcTemplate jdbc;

    String token;

    @BeforeEach
    void setUp() throws Exception {
        clock.set(TestClockConfig.F0);
        login();
    }

    void login() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"Demo2026!\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        token = JsonPath.read(body, "$.token");
    }

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM version WHERE id = 9001");
        jdbc.update("DELETE FROM modelo WHERE id = 9001");
        jdbc.update("DELETE FROM cliente WHERE numero_documento IN ('50000001','50000002')");
    }

    // ---- cuerpos reutilizados (seccion 1) ----

    static Map<String, Object> b1() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tipoDocumento", "DNI");
        m.put("numeroDocumento", "30123456");
        m.put("tipoVehiculo", "AUTO");
        m.put("anioFabricacion", 2018);
        m.put("versionId", 31);
        m.put("tipoUso", "PARTICULAR");
        m.put("patente", "abc123");
        m.put("plan", "TERCEROS_COMPLETO");
        m.put("sumaAsegurada", 10800000);
        return m;
    }

    static Map<String, Object> b2() {
        Map<String, Object> m = b1();
        m.put("tipoDocumento", "CUIT");
        m.put("numeroDocumento", "30-71234567-1");
        m.put("tipoVehiculo", "CAMION");
        m.put("anioFabricacion", 2014);
        m.put("versionId", 211);
        m.put("tipoUso", "TRANSPORTE_CARGA");
        m.put("patente", "XYZ789");
        m.put("plan", "RC");
        m.put("sumaAsegurada", 50000000);
        return m;
    }

    static Map<String, Object> b6() {
        Map<String, Object> m = b1();
        m.put("numeroDocumento", "8765432");
        m.put("tipoVehiculo", "MOTO");
        m.put("anioFabricacion", 2022);
        m.put("versionId", 71);
        m.put("tipoUso", "DELIVERY");
        m.put("patente", "MNB456");
        m.put("plan", "TODO_RIESGO");
        m.put("sumaAsegurada", 2000000);
        return m;
    }

    static Map<String, Object> con(Map<String, Object> base, Object... pares) {
        Map<String, Object> m = new LinkedHashMap<>(base);
        for (int i = 0; i < pares.length; i += 2) {
            m.put((String) pares[i], pares[i + 1]);
        }
        return m;
    }

    static Map<String, Object> sin(Map<String, Object> base, String campo) {
        Map<String, Object> m = new LinkedHashMap<>(base);
        m.remove(campo);
        return m;
    }

    static String json(Map<String, Object> m) {
        return m.entrySet().stream().map(e -> "\"" + e.getKey() + "\":" + valor(e.getValue()))
            .collect(Collectors.joining(",", "{", "}"));
    }

    static String valor(Object v) {
        if (v instanceof String s) {
            return "\"" + s + "\"";
        }
        if (v instanceof List<?> l) {
            return l.stream().map(CalculoApiTest::valor).collect(Collectors.joining(",", "[", "]"));
        }
        return String.valueOf(v);
    }

    ResultActions calcular(Map<String, Object> cuerpo) throws Exception {
        return mvc.perform(post("/api/cotizaciones/calcular").header("Authorization", "Bearer " + token)
            .contentType(APPLICATION_JSON).content(json(cuerpo)));
    }

    /** Texto crudo del JSON: verifica tambien los 2 decimales ("46332.00"). */
    void raw(ResultActions r, String fragmento) throws Exception {
        r.andExpect(content().string(containsString(fragmento)));
    }

    void error(ResultActions r, int http, String codigo, String campo) throws Exception {
        r.andExpect(status().is(http)).andExpect(jsonPath("$.codigo").value(codigo));
        if (campo != null) {
            r.andExpect(jsonPath("$.campo").value(campo));
        }
    }

    void insertarCliente(String dni, String nacimiento) {
        jdbc.update("INSERT INTO cliente (tipo_documento, numero_documento, nombre, apellido, fecha_nacimiento, "
            + "email, telefono, domicilio, codigo_postal, ubicacion_id) VALUES ('DNI', ?, 'Prueba', 'Fixture', "
            + "?::date, 'prueba@cliente.test', '11-0000-0000', 'Calle Prueba 1', '1000', 1)", dni, nacimiento);
    }

    void insertarVersionSinValuacion() {
        jdbc.update("INSERT INTO modelo (id, marca_id, nombre, disponible_desde) OVERRIDING SYSTEM VALUE "
            + "VALUES (9001, 2, 'Modelo de prueba', 2010)");
        jdbc.update("INSERT INTO version (id, modelo_id, nombre, valor_0km) OVERRIDING SYSTEM VALUE "
            + "VALUES (9001, 9001, 'Base', NULL)");
    }

    // ---- seccion 5 ----

    /** CA-PRE-01 */
    @Test
    void matchesManualExample1() throws Exception {
        ResultActions r = calcular(b1()).andExpect(status().isOk())
            .andExpect(jsonPath("$.cliente.edad").value(22))
            .andExpect(jsonPath("$.cliente.zona").value("ZONA_1"))
            .andExpect(jsonPath("$.vehiculo.tipo").value("AUTO"))
            .andExpect(jsonPath("$.vehiculo.marca").value("Volkswagen"))
            .andExpect(jsonPath("$.vehiculo.modelo").value("Gol"))
            .andExpect(jsonPath("$.vehiculo.version").value("Base"))
            .andExpect(jsonPath("$.vehiculo.antiguedad").value(8))
            .andExpect(jsonPath("$.vehiculo.patente").value("ABC123"))
            .andExpect(jsonPath("$.vehiculo.tipoUso").value("PARTICULAR"))
            .andExpect(jsonPath("$.plan.codigo").value("TERCEROS_COMPLETO"))
            .andExpect(jsonPath("$.plan.nombre").value("Terceros completo"))
            .andExpect(jsonPath("$.desglose.length()").value(5))
            .andExpect(jsonPath("$.desglose[0].concepto").value("Base del plan"))
            .andExpect(jsonPath("$.desglose[0].factor").doesNotExist())
            .andExpect(jsonPath("$.desglose[1].concepto").value("Factor geográfico"))
            .andExpect(jsonPath("$.desglose[2].concepto").value("Factor de uso"))
            .andExpect(jsonPath("$.desglose[3].concepto").value("Factor de antigüedad"))
            .andExpect(jsonPath("$.desglose[4].concepto").value("Factor de edad"));
        raw(r, "\"tasaMensual\":0.0025");
        raw(r, "\"asegurada\":10800000.00");
        raw(r, "\"sugerida\":10800000.00");
        raw(r, "\"minima\":8640000.00");
        raw(r, "\"maxima\":12960000.00");
        raw(r, "\"importe\":27000.00");
        raw(r, "\"factor\":1.20,\"importe\":32400.00");
        raw(r, "\"factor\":1.00,\"importe\":32400.00");
        raw(r, "\"factor\":1.10,\"importe\":35640.00");
        raw(r, "\"factor\":1.30,\"importe\":46332.00");
        raw(r, "\"primaMensual\":46332.00");
        raw(r, "\"porcentajeImpuesto\":0.21");
        raw(r, "\"impuestos\":9729.72");
        raw(r, "\"totalMensual\":56061.72");
    }

    /** CA-PRE-02 */
    @Test
    void matchesManualExample2() throws Exception {
        ResultActions r = calcular(b2()).andExpect(status().isOk())
            .andExpect(jsonPath("$.cliente.edad").doesNotExist())
            .andExpect(jsonPath("$.vehiculo.antiguedad").value(12));
        raw(r, "\"tasaMensual\":0.0010");
        raw(r, "\"sugerida\":44000000.00");
        raw(r, "\"minima\":35200000.00");
        raw(r, "\"maxima\":52800000.00");
        raw(r, "\"importe\":50000.00");
        raw(r, "\"factor\":1.10,\"importe\":55000.00");
        raw(r, "\"factor\":1.25,\"importe\":68750.00");
        raw(r, "\"factor\":1.20,\"importe\":82500.00");
        raw(r, "\"factor\":1.00,\"importe\":82500.00");
        raw(r, "\"primaMensual\":82500.00");
        raw(r, "\"impuestos\":17325.00");
        raw(r, "\"totalMensual\":99825.00");
    }

    /** CA-PRE-03 */
    @Test
    void roundsOnlyAtTheEnd_Case6() throws Exception {
        ResultActions r = calcular(b6()).andExpect(status().isOk())
            .andExpect(jsonPath("$.cliente.edad").value(72))
            .andExpect(jsonPath("$.vehiculo.antiguedad").value(4));
        raw(r, "\"tasaMensual\":0.0045");
        raw(r, "\"sugerida\":2000000.00");
        raw(r, "\"importe\":9000.00");
        raw(r, "\"factor\":0.95,\"importe\":8550.00");
        raw(r, "\"factor\":1.30,\"importe\":11115.00");
        raw(r, "\"factor\":1.05,\"importe\":11670.75");
        raw(r, "\"factor\":1.15,\"importe\":13421.36");
        raw(r, "\"primaMensual\":13421.36");
        raw(r, "\"impuestos\":2818.49");
        raw(r, "\"totalMensual\":16239.85");
    }

    /** CA-PRE-04 */
    @Test
    void calculateDoesNotSave() throws Exception {
        calcular(b1()).andExpect(status().isOk());
        // Opcion (a): GET /cotizaciones aun no existe (etapa 8). Se verifica por base que calcular no guarda;
        // la asercion por listado (contenido vacio, totalElementos 0) se suma en la etapa 8.
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cotizacion", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM secuencia", Long.class)).isZero();
    }

    /** CA-PRE-11 */
    @Test
    void priceIgnoresDeductiblesAndAddons_P3() throws Exception {
        Map<String, Object> m = con(b1(), "franquicia", 5000, "adicionales", List.of("granizo"));
        raw(calcular(m).andExpect(status().isOk()), "\"primaMensual\":46332.00");
    }

    /** CA-PRE-12 */
    @Test
    void allPlansWorkForAllTypes_P2() throws Exception {
        raw(calcular(con(b1(), "plan", "RC")).andExpect(status().isOk()), "\"primaMensual\":18532.80");
        raw(calcular(con(b1(), "plan", "TODO_RIESGO")).andExpect(status().isOk()), "\"primaMensual\":83397.60");
    }

    /** CA-PRE-13 */
    @Test
    void usesManufactureYearForAge_V2() throws Exception {
        int[] anios = {2017, 2016, 2015};
        int[] antig = {9, 10, 11};
        String[] factor = {"1.10", "1.10", "1.20"};
        String[] sugerida = {"9900000.00", "9000000.00", "8100000.00"};
        for (int i = 0; i < 3; i++) {
            ResultActions r = calcular(con(b1(), "anioFabricacion", anios[i],
                "sumaAsegurada", new java.math.BigDecimal(sugerida[i]).toPlainString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehiculo.antiguedad").value(antig[i]))
                .andExpect(jsonPath("$.desglose[3].factor").value(Double.parseDouble(factor[i])));
            raw(r, "\"sugerida\":" + sugerida[i]);
        }
    }

    // ---- seccion 6 ----

    /** CA-VAL-11 */
    @Test
    void rejectsUnderageClient_C5() throws Exception {
        insertarCliente("50000001", "2008-11-20");
        calcular(con(b1(), "numeroDocumento", "50000001")).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("CLIENTE_MENOR_DE_EDAD"))
            .andExpect(jsonPath("$.mensaje").value("El cliente debe ser mayor de 18 años"));
    }

    /** CA-VAL-12 */
    @Test
    void acceptsClientTurning18Today_C5() throws Exception {
        insertarCliente("50000002", "2008-11-19");
        calcular(con(b1(), "numeroDocumento", "50000002")).andExpect(status().isOk())
            .andExpect(jsonPath("$.desglose[4].factor").value(1.30));
    }

    /** CA-VAL-13 */
    @Test
    void acceptsClientTurning18Yesterday_C5() throws Exception {
        clock.set(OffsetDateTime.parse("2026-11-20T10:00:00-03:00").toInstant());
        login(); // el token de setUp (emitido el 19/11) ya vencio con la sesion de 8 h
        insertarCliente("50000001", "2008-11-20");
        calcular(con(b1(), "numeroDocumento", "50000001")).andExpect(status().isOk());
    }

    /** CA-VAL-14 */
    @Test
    void rejectsUnknownClientOnQuote_C1() throws Exception {
        error(calcular(con(b1(), "numeroDocumento", "99999999")), 404, "CLIENTE_NO_ENCONTRADO", null);
    }

    /** CA-VAL-15 */
    @Test
    void rejectsYearBefore2010_V3() throws Exception {
        error(calcular(con(b1(), "anioFabricacion", 2009)), 400, "PARAMETRO_INVALIDO", "anioFabricacion");
    }

    /** CA-VAL-16 */
    @Test
    void rejectsFutureYear_V3() throws Exception {
        error(calcular(con(b1(), "anioFabricacion", 2027)), 400, "PARAMETRO_INVALIDO", "anioFabricacion");
    }

    /** CA-VAL-17: la suma se ajusta a la sugerida de la version 11 en 2010 (rango 5.280.000 a 7.920.000). */
    @Test
    void acceptsYear2010_V3() throws Exception {
        calcular(con(b1(), "versionId", 11, "anioFabricacion", 2010, "sumaAsegurada", 6600000))
            .andExpect(status().isOk());
    }

    /** CA-VAL-18 */
    @Test
    void rejectsUnknownVehicleTypeOnQuote_V1() throws Exception {
        error(calcular(con(b1(), "tipoVehiculo", "BICICLETA")), 400, "PARAMETRO_INVALIDO", "tipoVehiculo");
    }

    /** CA-VAL-19 */
    @Test
    void rejectsVersionOfAnotherType_V4() throws Exception {
        error(calcular(con(b1(), "tipoVehiculo", "MOTO")), 400, "PARAMETRO_INVALIDO", "versionId");
    }

    /** CA-VAL-20 */
    @Test
    void rejectsModelNotAvailableOnQuote_V4() throws Exception {
        error(calcular(con(b1(), "versionId", 41, "anioFabricacion", 2017)), 400, "PARAMETRO_INVALIDO",
            "anioFabricacion");
    }

    /** CA-VAL-21 */
    @Test
    void rejectsUseNotAllowedForType_V5() throws Exception {
        error(calcular(con(b6(), "tipoUso", "TAXI_REMIS")), 400, "PARAMETRO_INVALIDO", "tipoUso");
    }

    /** CA-VAL-22 */
    @Test
    void rejectsPlateWithTwoLetters_V6() throws Exception {
        calcular(con(b1(), "patente", "AB1234")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("PATENTE_INVALIDA"))
            .andExpect(jsonPath("$.mensaje").value("La patente debe tener el formato ABC123"))
            .andExpect(jsonPath("$.campo").value("patente"));
    }

    /** CA-VAL-23 */
    @Test
    void rejectsMercosurPlate_V6() throws Exception {
        error(calcular(con(b1(), "patente", "AB123CD")), 400, "PATENTE_INVALIDA", "patente");
    }

    /** CA-VAL-24 */
    @Test
    void rejectsShortPlate_V6() throws Exception {
        error(calcular(con(b1(), "patente", "ABC12")), 400, "PATENTE_INVALIDA", "patente");
    }

    /** CA-VAL-25 */
    @Test
    void storesPlateUppercase_V6() throws Exception {
        calcular(con(b1(), "patente", "abc123")).andExpect(status().isOk())
            .andExpect(jsonPath("$.vehiculo.patente").value("ABC123"));
    }

    /** CA-VAL-26 */
    @Test
    void acceptsSumAtBothLimits_S5() throws Exception {
        calcular(con(b1(), "sumaAsegurada", 8640000)).andExpect(status().isOk());
        calcular(con(b1(), "sumaAsegurada", 12960000)).andExpect(status().isOk());
    }

    /** CA-VAL-27 */
    @Test
    void rejectsSumBelowMinimum_S5() throws Exception {
        calcular(con(b1(), "sumaAsegurada", 8639999)).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("SUMA_FUERA_DE_RANGO"))
            .andExpect(jsonPath("$.mensaje").value(MSG_RANGO))
            .andExpect(jsonPath("$.campo").value("sumaAsegurada"));
    }

    /** CA-VAL-28 */
    @Test
    void rejectsSumAboveMaximum_S5() throws Exception {
        calcular(con(b1(), "sumaAsegurada", 12960001)).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("SUMA_FUERA_DE_RANGO"))
            .andExpect(jsonPath("$.mensaje").value(MSG_RANGO));
    }

    /** PEN-53 / DEC-060: la suma asegurada admite como maximo 2 decimales; con mas se rechaza sin redondear. */
    @Test
    void rejectsInsuredSumWithMoreThanTwoDecimals_DEC060() throws Exception {
        error(calcular(con(b1(), "sumaAsegurada", new java.math.BigDecimal("8639999.995"))), 400,
            "PARAMETRO_INVALIDO", "sumaAsegurada");
        error(calcular(con(b1(), "sumaAsegurada", new java.math.BigDecimal("10800000.001"))), 400,
            "PARAMETRO_INVALIDO", "sumaAsegurada");
    }

    /** DEC-060: dos decimales (y ceros de mas) siguen siendo validos. */
    @Test
    void acceptsInsuredSumWithTwoDecimals_DEC060() throws Exception {
        calcular(con(b1(), "sumaAsegurada", new java.math.BigDecimal("10800000.50"))).andExpect(status().isOk());
        calcular(con(b1(), "sumaAsegurada", new java.math.BigDecimal("10800000.500"))).andExpect(status().isOk());
    }

    /** CA-VAL-29 */
    @Test
    void rejectsQuoteWhenNoValuation_S6() throws Exception {
        insertarVersionSinValuacion();
        calcular(con(b1(), "versionId", 9001)).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("SIN_VALUACION"))
            .andExpect(jsonPath("$.mensaje").value("No hay valuación disponible para este vehículo"));
    }

    /** CA-VAL-30 */
    @Test
    void rejectsUnknownPlan_P1() throws Exception {
        error(calcular(con(b1(), "plan", "PLATINO")), 400, "PARAMETRO_INVALIDO", "plan");
    }

    /** CA-VAL-31 */
    @Test
    void requiresExactlyOnePlan_P1() throws Exception {
        calcular(sin(b1(), "plan")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("CAMPO_OBLIGATORIO"))
            .andExpect(jsonPath("$.mensaje").value("Completá este campo"))
            .andExpect(jsonPath("$.campo").value("plan"));
    }

    /** CA-VAL-32 */
    @Test
    void requiresPlate() throws Exception {
        error(calcular(sin(b1(), "patente")), 400, "CAMPO_OBLIGATORIO", "patente");
    }

    /** CA-VAL-33 */
    @Test
    void requiresInsuredSum() throws Exception {
        error(calcular(sin(b1(), "sumaAsegurada")), 400, "CAMPO_OBLIGATORIO", "sumaAsegurada");
    }

    /** CA-VAL-34 */
    @Test
    void validationOrderDocumentFirst() throws Exception {
        error(calcular(con(b1(), "numeroDocumento", "123456", "patente", "AB1234")), 400, "DOCUMENTO_INVALIDO",
            null);
    }

    /** CA-VAL-35 */
    @Test
    void validationOrderAgeBeforeYear() throws Exception {
        insertarCliente("50000001", "2008-11-20");
        error(calcular(con(b1(), "numeroDocumento", "50000001", "anioFabricacion", 2009)), 422,
            "CLIENTE_MENOR_DE_EDAD", null);
    }

    /** CA-VAL-36 */
    @Test
    void validationOrderPlateBeforeSum() throws Exception {
        error(calcular(con(b1(), "patente", "AB1234", "sumaAsegurada", 1)), 400, "PATENTE_INVALIDA", null);
    }

    @Test
    void rejectsCalculateWithoutToken() throws Exception {
        mvc.perform(post("/api/cotizaciones/calcular").contentType(APPLICATION_JSON).content(json(b1())))
            .andExpect(status().isUnauthorized());
    }
}
