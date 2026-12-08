package ar.com.segurosargentinos.cotizador.cotizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;

/**
 * Secciones 5 y 6 de criterios-de-aceptacion.md: POST /api/cotizaciones/calcular (HU-05). Los tests de la
 * seccion 6 (CA-VAL-11 a 36) se heredan de {@link ValidacionesCotizacionBase}; la misma bateria corre sobre
 * guardar en {@link GuardadoValidacionesApiTest}.
 */
@ApiTest
class CalculoApiTest extends ValidacionesCotizacionBase {

    @Override
    ResultActions enviar(Map<String, Object> cuerpo) throws Exception {
        return calcular(cuerpo);
    }

    @Override
    ResultMatcher exito() {
        return status().isOk();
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

    /** CA-PRE-04: calcular no guarda; el listado queda vacio y la secuencia COT sin filas. */
    @Test
    void calculateDoesNotSave() throws Exception {
        calcular(b1()).andExpect(status().isOk());
        listar("").andExpect(status().isOk())
            .andExpect(jsonPath("$.contenido.length()").value(0))
            .andExpect(jsonPath("$.totalElementos").value(0));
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

    @Test
    void rejectsCalculateWithoutToken() throws Exception {
        mvc.perform(post("/api/cotizaciones/calcular").contentType(APPLICATION_JSON).content(json(b1())))
            .andExpect(status().isUnauthorized());
    }
}
