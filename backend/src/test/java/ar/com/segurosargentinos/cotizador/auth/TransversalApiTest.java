package ar.com.segurosargentinos.cotizador.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import ar.com.segurosargentinos.cotizador.testsupport.MutableClock;
import ar.com.segurosargentinos.cotizador.testsupport.TestClockConfig;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Seccion 10 de criterios-de-aceptacion: transversales (seguridad, salud, CORS, rutas inexistentes). */
@ApiTest
class TransversalApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    MutableClock clock;

    @BeforeEach
    void resetClock() {
        clock.set(TestClockConfig.F0);
    }

    String tokenDeAna() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"Demo2026!\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    /**
     * CA-SEG-01 (PARCIAL en la etapa 3): solo cubre las respuestas de login (exito y error) y el 404.
     * Se completa en las etapas 5 a 8 al sumar cliente, calcular, guardar, emitir y consultas.
     */
    @Test
    void noSensitiveFieldsInResponses() throws Exception {
        String ok = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"Demo2026!\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String mal = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"mala\"}"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String noExiste = mvc.perform(get("/api/nada").header("Authorization", "Bearer " + tokenDeAna()))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        for (String cuerpo : new String[] {ok, mal, noExiste}) {
            assertThat(cuerpo).doesNotContainIgnoringCase("password").doesNotContain("$2a$").doesNotContain("$2b$");
        }
    }

    /** CA-SEG-02: ninguna ruta de administracion responde 2xx (con y sin sesion). */
    @Test
    void noEndpointsToManageMasterData() throws Exception {
        List<Supplier<MockHttpServletRequestBuilder>> pedidos = List.of(
                () -> get("/api/productores"),
                () -> post("/api/productores").contentType(APPLICATION_JSON).content("{}"),
                () -> put("/api/catalogo/planes").contentType(APPLICATION_JSON).content("{}"),
                () -> delete("/api/polizas/1"));
        String auth = "Bearer " + tokenDeAna();
        for (Supplier<MockHttpServletRequestBuilder> p : pedidos) {
            mvc.perform(p.get()).andExpect(status().is4xxClientError());
            mvc.perform(p.get().header("Authorization", auth)).andExpect(status().is4xxClientError());
        }
    }

    /** CA-SEG-04 */
    @Test
    void healthEndpointIsUpWithoutDetails() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"status\":\"UP\"}", true))
                .andExpect(jsonPath("$.groups").doesNotExist())
                .andExpect(jsonPath("$.components").doesNotExist())
                .andExpect(jsonPath("$.details").doesNotExist())
                .andExpect(content().string(not(containsString("details"))));
    }

    /** CA-SEG-05: origen ajeno sin Access-Control-Allow-Origin; el configurado si lo recibe. */
    @Test
    void rejectsForeignOrigin() throws Exception {
        mvc.perform(get("/actuator/health").header("Origin", "http://sitio-ajeno.example"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        mvc.perform(get("/actuator/health").header("Origin", "http://localhost:4200"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    /** CA-SEG-07: 404 con formato {codigo, mensaje, campo} (con sesion; sin sesion responde 401 NO_AUTENTICADO). */
    @Test
    void unknownRouteReturnsJsonError() throws Exception {
        mvc.perform(get("/api/nada").header("Authorization", "Bearer " + tokenDeAna()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo", not(emptyOrNullString())))
                .andExpect(jsonPath("$.mensaje", not(emptyOrNullString())))
                .andExpect(jsonPath("$.campo").value((Object) null))
                .andExpect(content().string(not(containsString("timestamp"))));
    }
}
