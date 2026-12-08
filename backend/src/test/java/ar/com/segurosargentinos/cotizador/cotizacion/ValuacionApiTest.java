package ar.com.segurosargentinos.cotizador.cotizacion;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import ar.com.segurosargentinos.cotizador.testsupport.MutableClock;
import ar.com.segurosargentinos.cotizador.testsupport.TestClockConfig;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Seccion CA-VAL-01..10: valuacion (HU-04). */
@ApiTest
class ValuacionApiTest {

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
        String body = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"Demo2026!\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        token = JsonPath.read(body, "$.token");
    }

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM version WHERE id = 9001");
        jdbc.update("DELETE FROM modelo WHERE id = 9001");
    }

    ResultActions pedir(String url) throws Exception {
        return mvc.perform(get(url).header("Authorization", "Bearer " + token));
    }

    void importes(ResultActions r, String path, String esperado) throws Exception {
        // Texto crudo del JSON: verifica tambien los 2 decimales ("10800000.00"), no solo el valor.
        String clave = path.substring(2);
        r.andExpect(content().string(containsString("\"" + clave + "\":" + new BigDecimal(esperado).toPlainString())));
    }

    /** CA-VAL-01 */
    @Test
    void computesSuggestedMinMax_S3() throws Exception {
        ResultActions r = pedir("/api/valuacion?versionId=31&anio=2018").andExpect(status().isOk())
            .andExpect(jsonPath("$.valor0km").value(18000000))
            .andExpect(jsonPath("$.antiguedad").value(8));
        importes(r, "$.sugerida", "10800000.00");
        importes(r, "$.minima", "8640000.00");
        importes(r, "$.maxima", "12960000.00");
    }

    /** CA-VAL-02 */
    @Test
    void suggestedSumAppliesFloor_S2() throws Exception {
        ResultActions r = pedir("/api/valuacion?versionId=11&anio=2010").andExpect(status().isOk())
            .andExpect(jsonPath("$.antiguedad").value(16));
        importes(r, "$.sugerida", "6600000.00");
        importes(r, "$.minima", "5280000.00");
        importes(r, "$.maxima", "7920000.00");
    }

    /** CA-VAL-03 */
    @Test
    void floorNotAppliedYet_S2() throws Exception {
        ResultActions r = pedir("/api/valuacion?versionId=11&anio=2013").andExpect(status().isOk())
            .andExpect(jsonPath("$.antiguedad").value(13));
        importes(r, "$.sugerida", "7700000.00");
    }

    /** CA-VAL-04 */
    @Test
    void floorReachedAtAge14_S2() throws Exception {
        ResultActions r = pedir("/api/valuacion?versionId=11&anio=2012").andExpect(status().isOk())
            .andExpect(jsonPath("$.antiguedad").value(14));
        importes(r, "$.sugerida", "6600000.00");
    }

    /** CA-VAL-05 */
    @Test
    void currentYearVehicleHasNoDepreciation_S2() throws Exception {
        ResultActions r = pedir("/api/valuacion?versionId=31&anio=2026").andExpect(status().isOk())
            .andExpect(jsonPath("$.antiguedad").value(0));
        importes(r, "$.sugerida", "18000000.00");
    }

    /** CA-VAL-06 */
    @Test
    void keepsAmountsWithoutRoundingToThousands_S4() throws Exception {
        ResultActions r = pedir("/api/valuacion?versionId=112&anio=2025").andExpect(status().isOk())
            .andExpect(jsonPath("$.valor0km").value(2070000));
        importes(r, "$.sugerida", "1966500.00");
        importes(r, "$.minima", "1573200.00");
        importes(r, "$.maxima", "2359800.00");
    }

    /** CA-VAL-07 */
    @Test
    void fullVersionIsBasePlus15Percent_S1() throws Exception {
        ResultActions r = pedir("/api/valuacion?versionId=32&anio=2026").andExpect(status().isOk())
            .andExpect(jsonPath("$.valor0km").value(20700000));
        importes(r, "$.sugerida", "20700000.00");
    }

    /** CA-VAL-08 */
    @Test
    void rejectsWhenNoValuation_S6() throws Exception {
        // F-4: el modelo 3 ya tiene Base y Full y el esquema (CHECK + UNIQUE) no admite una tercera
        // version, asi que la version 9001 sin valor 0 km va en un modelo temporal (misma marca, desde 2010).
        jdbc.update("INSERT INTO modelo (id, marca_id, nombre, disponible_desde) OVERRIDING SYSTEM VALUE "
            + "VALUES (9001, 2, 'Modelo de prueba', 2010)");
        jdbc.update("INSERT INTO version (id, modelo_id, nombre, valor_0km) OVERRIDING SYSTEM VALUE "
            + "VALUES (9001, 9001, 'Base', NULL)");
        pedir("/api/valuacion?versionId=9001&anio=2018")
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("SIN_VALUACION"))
            .andExpect(jsonPath("$.mensaje").value("No hay valuación disponible para este vehículo"));
    }

    /** CA-VAL-09 */
    @Test
    void rejectsUnknownVersion() throws Exception {
        pedir("/api/valuacion?versionId=999999&anio=2018")
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("VERSION_NO_ENCONTRADA"))
            .andExpect(jsonPath("$.mensaje").value("Versión no encontrada"));
    }

    /** CA-VAL-10 */
    @Test
    void rejectsModelNotAvailableThatYear_V4() throws Exception {
        pedir("/api/valuacion?versionId=41&anio=2017")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"))
            .andExpect(jsonPath("$.campo").value("anio"));
    }

    @Test
    void rejectsInvalidYearAndVersionParams() throws Exception {
        pedir("/api/valuacion?versionId=31&anio=2009").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campo").value("anio"));
        pedir("/api/valuacion?versionId=31&anio=2027").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campo").value("anio"));
        pedir("/api/valuacion?versionId=abc&anio=2018").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campo").value("versionId"));
    }

    @Test
    void rejectsValuationWithoutToken() throws Exception {
        mvc.perform(get("/api/valuacion?versionId=31&anio=2018")).andExpect(status().isUnauthorized());
    }
}
