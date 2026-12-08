package ar.com.segurosargentinos.cotizador.poliza;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.cotizacion.CotizacionTestSupportBase;
import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Secciones 8 y 9 (CA-EMI-01 a 23, CA-POL-01 a 06) y 401 sin token: emision y consulta de polizas (HU-09, HU-10). */
@ApiTest
class PolizaApiTest extends CotizacionTestSupportBase {

    private static final String DIEGO_EMAIL = "diego.sosa@aseguradora.test";

    static Instant en(String iso) {
        return OffsetDateTime.parse(iso).toInstant();
    }

    /** Cambia el reloj y vuelve a ingresar (el token de 8 h emitido antes ya habria vencido). */
    void ir(String iso) throws Exception {
        clock.set(en(iso));
        login();
    }

    ResultActions emitir(Object cotizacionId, String fechaInicio) throws Exception {
        return emitirCon(token, cotizacionId, fechaInicio == null ? "{}" : "{\"fechaInicio\":\"" + fechaInicio + "\"}");
    }

    ResultActions emitirCon(String tokenDe, Object cotizacionId, String cuerpo) throws Exception {
        return mvc.perform(post("/api/cotizaciones/" + cotizacionId + "/poliza")
            .header("Authorization", "Bearer " + tokenDe).contentType(APPLICATION_JSON).content(cuerpo));
    }

    ResultActions poliza(String tokenDe, Object id) throws Exception {
        return mvc.perform(get("/api/polizas/" + id).header("Authorization", "Bearer " + tokenDe));
    }

    String estadoCotizacion(long id) {
        return jdbc.queryForObject("SELECT estado FROM cotizacion WHERE id = ?", String.class, id);
    }

    long cantidadPolizas() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM poliza", Long.class);
    }

    // ---- emision ----

    /** CA-EMI-01 */
    @Test
    void emitsPolicyFromCalculatedQuote_E8() throws Exception {
        long id = guardarYObtenerId(b1());
        ResultActions r = emitir(id, "2026-11-20").andExpect(status().isCreated())
            .andExpect(jsonPath("$.numero").value("POL-2026-000001"))
            .andExpect(jsonPath("$.estado").value("ACTIVE"))
            .andExpect(jsonPath("$.fechaInicio").value("2026-11-20"))
            .andExpect(jsonPath("$.fechaFin").value("2027-11-20"))
            .andExpect(jsonPath("$.cotizacion.numero").value("COT-2026-000001"))
            .andExpect(jsonPath("$.cotizacion.id").value(id))
            .andExpect(jsonPath("$.id").isNumber());
        raw(r, "\"totalMensual\":56061.72");
    }

    /** CA-EMI-02 */
    @Test
    void setsQuoteEmittedOnEmission_E8() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-20").andExpect(status().isCreated());
        detalle(id).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("EMITTED"))
            .andExpect(jsonPath("$.poliza.numero").value("POL-2026-000001"));
    }

    /** CA-EMI-03 */
    @Test
    void policyShowsQuoteConditions_E6() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-20").andExpect(status().isCreated());
        jdbc.update("UPDATE plan SET tasa_mensual = 0.0030 WHERE codigo = 'TERCEROS_COMPLETO'");
        try {
            long polizaId = jdbc.queryForObject("SELECT id FROM poliza", Long.class);
            ResultActions r = poliza(token, polizaId).andExpect(status().isOk())
                .andExpect(jsonPath("$.plan.codigo").value("TERCEROS_COMPLETO"))
                .andExpect(jsonPath("$.plan.tasaMensual").value(0.0025))
                .andExpect(jsonPath("$.suma.asegurada").value(10800000.00));
            raw(r, "\"primaMensual\":46332.00");
            raw(r, "\"impuestos\":9729.72");
            raw(r, "\"totalMensual\":56061.72");
        } finally {
            jdbc.update("UPDATE plan SET tasa_mensual = 0.0025 WHERE codigo = 'TERCEROS_COMPLETO'");
        }
    }

    /** CA-EMI-04 */
    @Test
    void emitsWithoutApproval_E7() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-20").andExpect(status().isCreated());
        // no existe ninguna ruta de aprobacion
        mvc.perform(post("/api/cotizaciones/" + id + "/aprobar").header("Authorization", "Bearer " + token))
            .andExpect(status().isNotFound());
        mvc.perform(post("/api/cotizaciones/" + id + "/aprobacion").header("Authorization", "Bearer " + token))
            .andExpect(status().isNotFound());
    }

    /** CA-EMI-05 */
    @Test
    void acceptsStartToday_E4() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-19").andExpect(status().isCreated());
    }

    /** CA-EMI-06 */
    @Test
    void acceptsStartPlus30Days_E4() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-12-19").andExpect(status().isCreated());
    }

    /** CA-EMI-07 */
    @Test
    void rejectsYesterday_E4() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-18").andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("FECHA_INICIO_INVALIDA"))
            .andExpect(jsonPath("$.mensaje").value("La fecha de inicio debe estar entre hoy y los próximos 30 días"))
            .andExpect(jsonPath("$.campo").value("fechaInicio"));
    }

    /** CA-EMI-08 */
    @Test
    void rejectsPlus31Days_E4() throws Exception {
        long id = guardarYObtenerId(b1());
        error(emitir(id, "2026-12-20"), 422, "FECHA_INICIO_INVALIDA", "fechaInicio");
    }

    /** CA-EMI-09 */
    @Test
    void requiresStartDate_E4() throws Exception {
        long id = guardarYObtenerId(b1());
        error(emitir(id, null), 400, "CAMPO_OBLIGATORIO", "fechaInicio");
    }

    /** CA-EMI-10 */
    @Test
    void rejectsMalformedDate() throws Exception {
        long id = guardarYObtenerId(b1());
        error(emitir(id, "2026-13-45"), 400, "PARAMETRO_INVALIDO", "fechaInicio");
    }

    /** CA-EMI-11 */
    @Test
    void failedEmissionChangesNothing_E4() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-18").andExpect(status().isUnprocessableEntity());
        assertThat(estadoCotizacion(id)).isEqualTo("CALCULATED");
        assertThat(cantidadPolizas()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM secuencia WHERE tipo = 'POL'", Long.class)).isZero();
    }

    /** CA-EMI-12 */
    @Test
    void rejectsEmittingTwice_E2() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-20").andExpect(status().isCreated());
        emitir(id, "2026-11-20").andExpect(status().isConflict())
            .andExpect(jsonPath("$.codigo").value("COTIZACION_YA_EMITIDA"))
            .andExpect(jsonPath("$.mensaje").value("Esta cotización ya fue emitida (póliza POL-2026-000001)"));
    }

    /** CA-EMI-13: dos pedidos simultaneos con hilos reales. */
    @Test
    void createsOnlyOnePolicyOnDoubleSubmit_E2() throws Exception {
        long id = guardarYObtenerId(b1());
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> futuros = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                Callable<Integer> pedido = () -> {
                    salida.await();
                    return emitir(id, "2026-11-20").andReturn().getResponse().getStatus();
                };
                futuros.add(pool.submit(pedido));
            }
            salida.countDown();
            List<Integer> estados = new ArrayList<>();
            for (Future<Integer> f : futuros) {
                estados.add(f.get(30, TimeUnit.SECONDS));
            }
            assertThat(estados).containsExactlyInAnyOrder(201, 409);
        } finally {
            pool.shutdownNow();
        }
        assertThat(cantidadPolizas()).isEqualTo(1L);
        assertThat(jdbc.queryForObject("SELECT ultimo_valor FROM secuencia WHERE tipo = 'POL'", Integer.class))
            .isEqualTo(1);
    }

    /** CA-EMI-14 */
    @Test
    void rejectsExpiredQuote_E3() throws Exception {
        long id = guardarYObtenerId(b1());
        ir("2026-12-05T10:00:00-03:00");
        emitir(id, "2026-12-05").andExpect(status().isConflict())
            .andExpect(jsonPath("$.codigo").value("COTIZACION_VENCIDA"))
            .andExpect(jsonPath("$.mensaje").value("La cotización está vencida. Generá una nueva"));
        assertThat(estadoCotizacion(id)).isEqualTo("EXPIRED");
        assertThat(cantidadPolizas()).isZero();
    }

    /** CA-EMI-15 */
    @Test
    void emitsOnDay15_E3() throws Exception {
        long id = guardarYObtenerId(b1());
        ir("2026-12-04T10:00:00-03:00");
        emitir(id, "2026-12-04").andExpect(status().isCreated());
    }

    /** CA-EMI-16 */
    @Test
    void rejectsEmittingNonCalculatedQuote_E1() throws Exception {
        long id = guardarYObtenerId(b1());
        jdbc.update("UPDATE cotizacion SET estado = 'EXPIRED' WHERE id = ?", id);
        error(emitir(id, "2026-11-20"), 409, "COTIZACION_VENCIDA", null);
    }

    /** CA-EMI-17 */
    @Test
    void endsSameDayNextYear_E5() throws Exception {
        long id = guardarYObtenerId(b1());
        // 2026-12-31 esta a mas de 30 dias del 19/11? No: son 42; se usa el limite superior del rango
        // con el reloj del criterio (2026-11-19) la fecha 2026-12-31 excede hoy + 30, por eso se mueve el reloj
        // al 2026-12-04 (ultimo dia de vigencia de la cotizacion), desde donde 2026-12-31 esta a 27 dias.
        ir("2026-12-04T10:00:00-03:00");
        emitir(id, "2026-12-31").andExpect(status().isCreated())
            .andExpect(jsonPath("$.fechaFin").value("2027-12-31"));
    }

    /** CA-EMI-18 */
    @Test
    void endsFeb28NextYear_E5() throws Exception {
        ir("2027-02-20T10:00:00-03:00");
        long id = guardarYObtenerId(b1());
        emitir(id, "2027-02-28").andExpect(status().isCreated())
            .andExpect(jsonPath("$.fechaFin").value("2028-02-28"));
    }

    /** CA-EMI-19 */
    @Test
    void leapDayEndsFeb28_E5() throws Exception {
        ir("2028-02-20T10:00:00-03:00");
        long id = guardarYObtenerId(b1());
        emitir(id, "2028-02-29").andExpect(status().isCreated())
            .andExpect(jsonPath("$.fechaFin").value("2029-02-28"));
    }

    /** CA-EMI-20 */
    @Test
    void rejectsFeb29InNonLeapYear_E5() throws Exception {
        ir("2027-02-20T10:00:00-03:00");
        long id = guardarYObtenerId(b1());
        error(emitir(id, "2027-02-29"), 400, "PARAMETRO_INVALIDO", "fechaInicio");
    }

    /** CA-EMI-21 */
    @Test
    void policyNumbersAreCorrelative_E9() throws Exception {
        long id1 = guardarYObtenerId(b1());
        emitir(id1, "2026-11-20").andExpect(status().isCreated());
        long id2 = guardarYObtenerId(b2());
        emitir(id2, "2026-11-20").andExpect(status().isCreated())
            .andExpect(jsonPath("$.numero").value("POL-2026-000002"));
    }

    /** CA-EMI-22 */
    @Test
    void policyNumberResetsEachYear_E9() throws Exception {
        long id1 = guardarYObtenerId(b1());
        emitir(id1, "2026-11-20").andExpect(status().isCreated());
        ir("2027-01-02T10:00:00-03:00");
        long id2 = guardarYObtenerId(b1());
        emitir(id2, "2027-01-02").andExpect(status().isCreated())
            .andExpect(jsonPath("$.numero").value("POL-2027-000001"));
    }

    /** CA-EMI-23 */
    @Test
    void otherProducerCannotEmit_E10() throws Exception {
        long id = guardarYObtenerId(b1());
        String diego = loginComo(DIEGO_EMAIL);
        emitirCon(diego, id, "{\"fechaInicio\":\"2026-11-20\"}").andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("COTIZACION_NO_ENCONTRADA"));
        assertThat(cantidadPolizas()).isZero();
    }

    // ---- consulta ----

    /** CA-POL-01 */
    @Test
    void hidesOtherProducersPolicy_E10() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-20").andExpect(status().isCreated());
        long polizaId = jdbc.queryForObject("SELECT id FROM poliza", Long.class);
        poliza(loginComo(DIEGO_EMAIL), polizaId).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("POLIZA_NO_ENCONTRADA"))
            .andExpect(jsonPath("$.mensaje").value("Póliza no encontrada"));
    }

    /** CA-POL-02 */
    @Test
    void unknownPolicyLooksLikeOthersPolicy_E10() throws Exception {
        poliza(token, 9999).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("POLIZA_NO_ENCONTRADA"))
            .andExpect(jsonPath("$.mensaje").value("Póliza no encontrada"));
    }

    /** CA-POL-03 */
    @Test
    void policyDetailShowsAllFields_5_4() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-20").andExpect(status().isCreated());
        long polizaId = jdbc.queryForObject("SELECT id FROM poliza", Long.class);
        ResultActions r = poliza(token, polizaId).andExpect(status().isOk())
            .andExpect(jsonPath("$.numero").value("POL-2026-000001"))
            .andExpect(jsonPath("$.estado").value("ACTIVE"))
            .andExpect(jsonPath("$.fechaInicio").value("2026-11-20"))
            .andExpect(jsonPath("$.fechaFin").value("2027-11-20"))
            .andExpect(jsonPath("$.cotizacion.numero").value("COT-2026-000001"))
            .andExpect(jsonPath("$.cliente.apellido").exists())
            .andExpect(jsonPath("$.vehiculo.patente").value("ABC123"))
            .andExpect(jsonPath("$.plan.codigo").value("TERCEROS_COMPLETO"))
            .andExpect(jsonPath("$.suma.asegurada").exists());
        raw(r, "\"primaMensual\":46332.00");
        raw(r, "\"impuestos\":9729.72");
        raw(r, "\"totalMensual\":56061.72");
    }

    /** CA-POL-04 */
    @Test
    void activeOnEndDate_8_2() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-20").andExpect(status().isCreated());
        long polizaId = jdbc.queryForObject("SELECT id FROM poliza", Long.class);
        ir("2027-11-20T10:00:00-03:00");
        poliza(token, polizaId).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ACTIVE"));
    }

    /** CA-POL-05 */
    @Test
    void policyExpiresAfterEndDate_8_2() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-11-20").andExpect(status().isCreated());
        long polizaId = jdbc.queryForObject("SELECT id FROM poliza", Long.class);
        ir("2027-11-21T10:00:00-03:00");
        poliza(token, polizaId).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("EXPIRED"));
        assertThat(jdbc.queryForObject("SELECT estado FROM poliza WHERE id = ?", String.class, polizaId))
            .isEqualTo("EXPIRED");
    }

    /** CA-POL-06 */
    @Test
    void futureStartPolicyIsActive_8_2() throws Exception {
        long id = guardarYObtenerId(b1());
        emitir(id, "2026-12-10").andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("ACTIVE"));
        long polizaId = jdbc.queryForObject("SELECT id FROM poliza", Long.class);
        poliza(token, polizaId).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ACTIVE"));
    }

    // ---- sin sesion (CA-AUT) ----

    @Test
    void policyEndpointsRequireToken_E10() throws Exception {
        mvc.perform(post("/api/cotizaciones/1/poliza").contentType(APPLICATION_JSON)
                .content("{\"fechaInicio\":\"2026-11-20\"}"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
        mvc.perform(get("/api/polizas/1")).andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }
}
