package ar.com.segurosargentinos.cotizador.cotizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import com.jayway.jsonpath.JsonPath;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Criterios CA-PRE-14 a CA-PRE-18: POST /api/cotizaciones/comparar (HU-20). */
@ApiTest
class CompararApiTest extends CotizacionTestSupportBase {

    private static final String[] PLANES = {"RC", "TERCEROS_COMPLETO", "TODO_RIESGO"};

    private ResultActions comparar(Map<String, Object> cuerpo) throws Exception {
        return mvc.perform(post("/api/cotizaciones/comparar").header("Authorization", "Bearer " + token)
            .contentType(APPLICATION_JSON).content(json(cuerpo)));
    }

    /** CA-PRE-14 */
    @Test
    void comparesThreePlans_P6() throws Exception {
        ResultActions r = comparar(sin(b1(), "plan")).andExpect(status().isOk())
            .andExpect(jsonPath("$.planes.length()").value(3))
            .andExpect(jsonPath("$.planes[0].plan.codigo").value("RC"))
            .andExpect(jsonPath("$.planes[0].plan.nombre").value("RC — Responsabilidad civil"))
            .andExpect(jsonPath("$.planes[1].plan.codigo").value("TERCEROS_COMPLETO"))
            .andExpect(jsonPath("$.planes[2].plan.codigo").value("TODO_RIESGO"));
        raw(r, "\"primaMensual\":18532.80,\"impuestos\":3891.89,\"totalMensual\":22424.69");
        raw(r, "\"primaMensual\":46332.00,\"impuestos\":9729.72,\"totalMensual\":56061.72");
        raw(r, "\"primaMensual\":83397.60,\"impuestos\":17513.50,\"totalMensual\":100911.10");
        raw(r, "\"asegurada\":10800000");
        raw(r, "\"minima\":8640000");
        raw(r, "\"maxima\":12960000");
    }

    /** CA-PRE-15 */
    @Test
    void compareMatchesCalculate_P6() throws Exception {
        String comparado = comparar(sin(b6(), "plan")).andExpect(status().isOk()).andReturn().getResponse()
            .getContentAsString();
        for (int i = 0; i < 3; i++) {
            String calculado = calcular(con(b6(), "plan", PLANES[i])).andExpect(status().isOk()).andReturn()
                .getResponse().getContentAsString();
            for (String campo : new String[] {"primaMensual", "impuestos", "totalMensual"}) {
                Number deComparar = JsonPath.read(comparado, "$.planes[" + i + "]." + campo);
                Number deCalcular = JsonPath.read(calculado, "$." + campo);
                assertThat(new java.math.BigDecimal(deComparar.toString()))
                    .isEqualByComparingTo(new java.math.BigDecimal(deCalcular.toString()));
            }
        }
    }

    /** CA-PRE-16 */
    @Test
    void compareDoesNotSave_P6() throws Exception {
        comparar(sin(b1(), "plan")).andExpect(status().isOk());
        listar("").andExpect(status().isOk())
            .andExpect(jsonPath("$.contenido.length()").value(0))
            .andExpect(jsonPath("$.totalElementos").value(0));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cotizacion", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM secuencia", Long.class)).isZero();
    }

    /** CA-PRE-17 */
    @Test
    void compareRejectsSumOutsideRange_S5() throws Exception {
        comparar(con(sin(b1(), "plan"), "sumaAsegurada", 8639999))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("SUMA_FUERA_DE_RANGO"))
            .andExpect(jsonPath("$.mensaje").value(
                "La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000"));
    }

    /** CA-PRE-18 */
    @Test
    void compareRejectsUnknownClient_C1() throws Exception {
        comparar(con(sin(b1(), "plan"), "numeroDocumento", "99999999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("CLIENTE_NO_ENCONTRADO"));
    }
}
