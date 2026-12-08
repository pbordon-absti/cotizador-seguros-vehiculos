package ar.com.segurosargentinos.cotizador.cotizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Seccion 7 (CA-COT-01 a 25), CA-SEG-06 y CA-EMI-24: guardar, estados, detalle y listado (HU-06 a HU-09). */
@ApiTest
class CotizacionApiTest extends CotizacionTestSupportBase {

    static Instant en(String iso) {
        return OffsetDateTime.parse(iso).toInstant();
    }

    /** Cambia el reloj y vuelve a ingresar (el token de 8 h emitido antes ya habria vencido). */
    void ir(String iso) throws Exception {
        clock.set(en(iso));
        login();
    }

    // ---- guardar ----

    /** CA-COT-01 */
    @Test
    void savesQuoteWithNumberAndState_Q7() throws Exception {
        ResultActions r = guardar(b1()).andExpect(status().isCreated())
            .andExpect(jsonPath("$.numero").value("COT-2026-000001"))
            .andExpect(jsonPath("$.estado").value("CALCULATED"))
            .andExpect(jsonPath("$.creadaEn").value("2026-11-19T10:00:00-03:00"))
            .andExpect(jsonPath("$.venceEl").value("2026-12-04"))
            .andExpect(jsonPath("$.id").isNumber());
        raw(r, "\"primaMensual\":46332.00");
        raw(r, "\"totalMensual\":56061.72");
    }

    /** CA-COT-02 */
    @Test
    void storesCreatorProducer_Q6() throws Exception {
        guardar(b1()).andExpect(status().isCreated());
        assertThat(jdbc.queryForObject("SELECT productor_id FROM cotizacion WHERE numero = 'COT-2026-000001'",
            Long.class)).isEqualTo(1L);
    }

    /** CA-COT-03 */
    @Test
    void quoteNumbersAreCorrelative_Q7() throws Exception {
        guardar(b1()).andExpect(status().isCreated());
        guardar(b2()).andExpect(status().isCreated()).andExpect(jsonPath("$.numero").value("COT-2026-000002"));
    }

    /** CA-COT-04 */
    @Test
    void quoteNumberResetsEachYear_Q7() throws Exception {
        guardar(b1()).andExpect(status().isCreated());
        guardar(b2()).andExpect(status().isCreated());
        ir("2027-01-02T10:00:00-03:00");
        guardar(b1()).andExpect(status().isCreated()).andExpect(jsonPath("$.numero").value("COT-2027-000001"));
        assertThat(jdbc.queryForObject("SELECT ultimo_valor FROM secuencia WHERE tipo = 'COT' AND anio = 2026",
            Integer.class)).isEqualTo(2);
    }

    /** CA-COT-05: dos guardados simultaneos reciben numeros distintos, sin fallos. */
    @Test
    void concurrentSavesGetDistinctNumbers_Q7() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CountDownLatch salida = new CountDownLatch(1);
            List<Future<String>> futuros = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                futuros.add(pool.submit(() -> {
                    salida.await();
                    return guardar(b1()).andExpect(status().isCreated()).andReturn().getResponse()
                        .getContentAsString();
                }));
            }
            salida.countDown();
            Set<String> numeros = new HashSet<>();
            for (Future<String> f : futuros) {
                numeros.add(JsonPath.read(f.get(30, TimeUnit.SECONDS), "$.numero"));
            }
            assertThat(numeros).containsExactlyInAnyOrder("COT-2026-000001", "COT-2026-000002");
        } finally {
            pool.shutdownNow();
        }
    }

    /** CA-COT-06 */
    @Test
    void ignoresAmountsSentByClient_Q1() throws Exception {
        ResultActions r = guardar(con(b1(), "primaMensual", 1, "totalMensual", 1)).andExpect(status().isCreated());
        raw(r, "\"primaMensual\":46332.00");
        raw(r, "\"totalMensual\":56061.72");
    }

    /** CA-COT-07: lo guardado es identico a lo que calcula calcular, para B1, B2 y B6. */
    @Test
    void savedQuoteEqualsRecomputedQuote_Q1() throws Exception {
        for (Map<String, Object> cuerpo : List.of(b1(), b2(), b6())) {
            String calculado = calcular(cuerpo).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
            String guardado = guardar(cuerpo).andExpect(status().isCreated()).andReturn().getResponse()
                .getContentAsString();
            for (String ruta : List.of("$.cliente", "$.vehiculo", "$.plan", "$.suma", "$.desglose",
                "$.primaMensual", "$.porcentajeImpuesto", "$.impuestos", "$.totalMensual")) {
                assertThat((Object) JsonPath.read(guardado, ruta)).as(ruta)
                    .isEqualTo(JsonPath.read(calculado, ruta));
            }
        }
    }

    /** CA-COT-08: lo guardado no cambia si cambian las tarifas. */
    @Test
    void quoteKeepsPricesAfterTariffChange_Q2() throws Exception {
        long id = guardarYObtenerId(b1());
        jdbc.update("UPDATE plan SET tasa_mensual = 0.0030 WHERE codigo = 'TERCEROS_COMPLETO'");
        try {
            ResultActions r = detalle(id).andExpect(status().isOk());
            raw(r, "\"tasaMensual\":0.0025");
            raw(r, "\"primaMensual\":46332.00");
        } finally {
            jdbc.update("UPDATE plan SET tasa_mensual = 0.0025 WHERE codigo = 'TERCEROS_COMPLETO'");
        }
    }

    /** CA-SEG-06: la fecha de negocio es la de Buenos Aires aunque en UTC ya sea el dia siguiente. */
    @Test
    void usesBuenosAiresDate() throws Exception {
        ir("2026-11-19T23:30:00-03:00");
        guardar(b1()).andExpect(status().isCreated()).andExpect(jsonPath("$.venceEl").value("2026-12-04"));
    }

    // ---- estados y vencimiento ----

    /** CA-COT-09 */
    @Test
    void validUntilEndOfDay15_Q3() throws Exception {
        long id = guardarYObtenerId(b1());
        ir("2026-12-04T23:59:59-03:00");
        detalle(id).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CALCULATED"));
    }

    /** CA-COT-10 */
    @Test
    void expiredOnDay16_Q3() throws Exception {
        long id = guardarYObtenerId(b1());
        ir("2026-12-05T00:00:00-03:00");
        detalle(id).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("EXPIRED"));
        assertThat(jdbc.queryForObject("SELECT estado FROM cotizacion WHERE id = ?", String.class, id))
            .isEqualTo("EXPIRED");
    }

    /** CA-COT-11 */
    @Test
    void matchesRelevamientoExample_Q3() throws Exception {
        ir("2026-12-01T10:00:00-03:00");
        long id = guardarYObtenerId(b1());
        ir("2026-12-16T10:00:00-03:00");
        detalle(id).andExpect(status().isOk()).andExpect(jsonPath("$.venceEl").value("2026-12-16"))
            .andExpect(jsonPath("$.estado").value("CALCULATED"));
        ir("2026-12-17T10:00:00-03:00");
        detalle(id).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("EXPIRED"));
    }

    /** CA-EMI-24: una cotizacion EMITTED nunca vence (la emision se simula por SQL; la ruta llega en la etapa 9). */
    @Test
    void emittedQuoteNeverExpires() throws Exception {
        long id = guardarYObtenerId(b1());
        jdbc.update("UPDATE cotizacion SET estado = 'EMITTED' WHERE id = ?", id);
        jdbc.update("INSERT INTO poliza (numero, cotizacion_id, fecha_inicio, fecha_fin, estado, emitida_en) "
            + "VALUES ('POL-2026-000001', ?, DATE '2026-11-20', DATE '2027-11-20', 'ACTIVE', "
            + "TIMESTAMPTZ '2026-11-19T10:00:00-03:00')", id);
        ir("2027-12-31T10:00:00-03:00");
        detalle(id).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("EMITTED"))
            .andExpect(jsonPath("$.poliza.numero").value("POL-2026-000001"))
            .andExpect(jsonPath("$.poliza.id").isNumber());
        assertThat(jdbc.queryForObject("SELECT estado FROM cotizacion WHERE id = ?", String.class, id))
            .isEqualTo("EMITTED");
    }

    /** CA-COT-12 */
    @Test
    void noEndpointModifiesSavedQuote_Q4() throws Exception {
        long id = guardarYObtenerId(b1());
        String ruta = "/api/cotizaciones/" + id;
        for (var req : List.of(put(ruta), patch(ruta), delete(ruta))) {
            mvc.perform(req.header("Authorization", "Bearer " + token).contentType("application/json")
                    .content(json(b1())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("RUTA_NO_ENCONTRADA"));
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cotizacion", Long.class)).isEqualTo(1L);
    }

    // ---- autorizacion por propiedad ----

    /** CA-COT-13 */
    @Test
    void hidesOtherProducersQuote_Q5() throws Exception {
        long id = guardarYObtenerId(b1());
        detalleCon(loginComo(DIEGO), id).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("COTIZACION_NO_ENCONTRADA"))
            .andExpect(jsonPath("$.mensaje").value("Cotización no encontrada"));
    }

    /** CA-COT-14 */
    @Test
    void unknownQuoteLooksLikeOthersQuote_Q5() throws Exception {
        detalle(9999).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("COTIZACION_NO_ENCONTRADA"))
            .andExpect(jsonPath("$.mensaje").value("Cotización no encontrada"));
    }

    /** CA-COT-15 */
    @Test
    void listShowsOnlyOwnQuotes_Q5() throws Exception {
        guardar(b1()).andExpect(status().isCreated());
        guardar(b2()).andExpect(status().isCreated());
        guardarCon(loginComo(DIEGO), b1()).andExpect(status().isCreated());
        listar("").andExpect(status().isOk())
            .andExpect(jsonPath("$.contenido.length()").value(2))
            .andExpect(jsonPath("$.contenido[0].numero").value("COT-2026-000002"))
            .andExpect(jsonPath("$.contenido[1].numero").value("COT-2026-000001"));
        String tokenDiego = loginComo(DIEGO);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/cotizaciones")
                .header("Authorization", "Bearer " + tokenDiego))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.contenido.length()").value(1))
            .andExpect(jsonPath("$.contenido[0].numero").value("COT-2026-000003"));
    }

    // ---- listado paginado ----

    /** Guarda n cotizaciones de Ana, una por segundo desde el instante dado (el ultimo es el mas reciente). */
    void guardarVarias(String desdeIso, int n) throws Exception {
        Instant inicio = en(desdeIso);
        clock.set(inicio);
        login();
        for (int i = 0; i < n; i++) {
            clock.set(inicio.plusSeconds(i));
            guardar(b1()).andExpect(status().isCreated());
        }
    }

    /** CA-COT-16 */
    @Test
    void listIsPagedMostRecentFirst_5_5() throws Exception {
        guardarVarias("2026-11-19T10:00:00-03:00", 25);
        ResultActions r = listar("").andExpect(status().isOk())
            .andExpect(jsonPath("$.contenido.length()").value(20))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(20))
            .andExpect(jsonPath("$.totalElementos").value(25))
            .andExpect(jsonPath("$.totalPaginas").value(2))
            .andExpect(jsonPath("$.contenido[0].numero").value("COT-2026-000025"))
            .andExpect(jsonPath("$.contenido[19].numero").value("COT-2026-000006"));
        List<String> fechas = JsonPath.read(r.andReturn().getResponse().getContentAsString(),
            "$.contenido[*].creadaEn");
        for (int i = 1; i < fechas.size(); i++) {
            assertThat(OffsetDateTime.parse(fechas.get(i - 1))).isAfter(OffsetDateTime.parse(fechas.get(i)));
        }
        r.andExpect(jsonPath("$.contenido[0].cliente").value("Lucía Fernández"))
            .andExpect(jsonPath("$.contenido[0].vehiculo.tipo").value("AUTO"))
            .andExpect(jsonPath("$.contenido[0].vehiculo.marca").value("Volkswagen"))
            .andExpect(jsonPath("$.contenido[0].vehiculo.modelo").value("Gol"))
            .andExpect(jsonPath("$.contenido[0].plan").value("Terceros completo"))
            .andExpect(jsonPath("$.contenido[0].estado").value("CALCULATED"))
            .andExpect(jsonPath("$.contenido[0].id").isNumber());
        raw(r, "\"totalMensual\":56061.72");
    }

    /** CA-COT-17 */
    @Test
    void lastPageAndBeyond_5_5() throws Exception {
        guardarVarias("2026-11-19T10:00:00-03:00", 25);
        listar("?page=1").andExpect(status().isOk()).andExpect(jsonPath("$.contenido.length()").value(5))
            .andExpect(jsonPath("$.page").value(1));
        listar("?page=2").andExpect(status().isOk()).andExpect(jsonPath("$.contenido.length()").value(0));
    }

    /** CA-COT-18 */
    @Test
    void acceptsMaxPageSize_5_5() throws Exception {
        guardarVarias("2026-11-19T10:00:00-03:00", 25);
        listar("?size=100").andExpect(status().isOk()).andExpect(jsonPath("$.contenido.length()").value(25))
            .andExpect(jsonPath("$.size").value(100)).andExpect(jsonPath("$.totalPaginas").value(1));
    }

    /** CA-COT-19 */
    @Test
    void rejectsSizeOver100_5_5() throws Exception {
        error(listar("?size=101"), 400, "PARAMETRO_INVALIDO", "size");
    }

    /** CA-COT-20 */
    @Test
    void rejectsInvalidPageParams_5_5() throws Exception {
        error(listar("?size=0"), 400, "PARAMETRO_INVALIDO", "size");
        error(listar("?page=-1"), 400, "PARAMETRO_INVALIDO", "page");
    }

    /** Parametros no numericos tambien son PARAMETRO_INVALIDO (la API no confia en el cliente). */
    @Test
    void rejectsNonNumericPageParams_5_5() throws Exception {
        error(listar("?size=abc"), 400, "PARAMETRO_INVALIDO", "size");
        error(listar("?page=x"), 400, "PARAMETRO_INVALIDO", "page");
    }

    /** CA-COT-21 */
    @Test
    void tieBreaksById_5_5() throws Exception {
        guardar(b1()).andExpect(status().isCreated());
        guardar(b2()).andExpect(status().isCreated());
        assertThat(jdbc.queryForObject("SELECT COUNT(DISTINCT creada_en) FROM cotizacion", Long.class))
            .isEqualTo(1L);
        listar("").andExpect(status().isOk())
            .andExpect(jsonPath("$.contenido[0].numero").value("COT-2026-000002"))
            .andExpect(jsonPath("$.contenido[1].numero").value("COT-2026-000001"));
    }

    /** CA-COT-22 */
    @Test
    void listShowsRealState_R37() throws Exception {
        long id = guardarYObtenerId(b1());
        ir("2026-12-05T10:00:00-03:00");
        listar("").andExpect(status().isOk()).andExpect(jsonPath("$.contenido[0].estado").value("EXPIRED"));
        assertThat(jdbc.queryForObject("SELECT estado FROM cotizacion WHERE id = ?", String.class, id))
            .isEqualTo("EXPIRED");
    }

    /** CA-COT-23: las 5 vencidas estan fuera de la pagina pedida y aun asi quedan EXPIRED. */
    @Test
    void pagingDoesNotSkipExpiryUpdate_5_5() throws Exception {
        guardarVarias("2026-11-19T10:00:00-03:00", 5);   // vencen el 2026-12-04
        guardarVarias("2026-12-01T10:00:00-03:00", 20);  // vencen el 2026-12-16
        ir("2026-12-05T10:00:00-03:00");
        listar("?page=0").andExpect(status().isOk()).andExpect(jsonPath("$.contenido.length()").value(20))
            .andExpect(jsonPath("$.contenido[0].estado").value("CALCULATED"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cotizacion WHERE estado = 'EXPIRED'", Long.class))
            .isEqualTo(5L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cotizacion WHERE estado = 'CALCULATED'", Long.class))
            .isEqualTo(20L);
    }

    // ---- detalle ----

    /** CA-COT-24 */
    @Test
    void detailShowsFullBreakdown_5_3() throws Exception {
        long id = guardarYObtenerId(b1());
        ResultActions r = detalle(id).andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.numero").value("COT-2026-000001"))
            .andExpect(jsonPath("$.estado").value("CALCULATED"))
            .andExpect(jsonPath("$.creadaEn").value("2026-11-19T10:00:00-03:00"))
            .andExpect(jsonPath("$.venceEl").value("2026-12-04"))
            .andExpect(jsonPath("$.cliente.nombre").value("Lucía"))
            .andExpect(jsonPath("$.cliente.apellido").value("Fernández"))
            .andExpect(jsonPath("$.cliente.edad").value(22))
            .andExpect(jsonPath("$.cliente.zona").value("ZONA_1"))
            .andExpect(jsonPath("$.vehiculo.marca").value("Volkswagen"))
            .andExpect(jsonPath("$.vehiculo.modelo").value("Gol"))
            .andExpect(jsonPath("$.vehiculo.version").value("Base"))
            .andExpect(jsonPath("$.vehiculo.antiguedad").value(8))
            .andExpect(jsonPath("$.vehiculo.patente").value("ABC123"))
            .andExpect(jsonPath("$.plan.codigo").value("TERCEROS_COMPLETO"))
            .andExpect(jsonPath("$.desglose.length()").value(5))
            .andExpect(jsonPath("$.poliza").value(nullValue()))
            .andExpect(jsonPath("$.productorId").doesNotExist())
            .andExpect(jsonPath("$.productor_id").doesNotExist())
            .andExpect(jsonPath("$.versionId").doesNotExist());
        raw(r, "\"asegurada\":10800000.00");
        raw(r, "\"minima\":8640000.00");
        raw(r, "\"maxima\":12960000.00");
        raw(r, "\"factor\":1.20,\"importe\":32400.00");
        raw(r, "\"factor\":1.30,\"importe\":46332.00");
        raw(r, "\"primaMensual\":46332.00");
        raw(r, "\"porcentajeImpuesto\":0.21");
        raw(r, "\"impuestos\":9729.72");
        raw(r, "\"totalMensual\":56061.72");
    }

    /** CA-COT-25 */
    @Test
    void quoteHasSingleVehicle_V7() throws Exception {
        long id = guardarYObtenerId(b1());
        detalle(id).andExpect(status().isOk())
            .andExpect(jsonPath("$.vehiculo").isMap())
            .andExpect(jsonPath("$.vehiculo.marca").value("Volkswagen"))
            .andExpect(jsonPath("$.vehiculos").doesNotExist());
    }
}
