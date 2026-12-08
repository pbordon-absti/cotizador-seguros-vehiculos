package ar.com.segurosargentinos.cotizador.cotizacion;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.MutableClock;
import ar.com.segurosargentinos.cotizador.testsupport.TestClockConfig;
import com.jayway.jsonpath.JsonPath;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Soporte comun de los tests de calcular, guardar, listar y detalle: fixtures F-0 a F-4 (criterios, seccion 1),
 * cuerpos B1, B2 y B6, y llamadas HTTP. No contiene tests.
 */
public abstract class CotizacionTestSupportBase {

    static final String ANA = "ana.torres@aseguradora.test";
    static final String DIEGO = "diego.sosa@aseguradora.test";

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected MutableClock clock;
    @Autowired
    protected JdbcTemplate jdbc;

    protected String token;

    @BeforeEach
    void setUp() throws Exception {
        limpiarCotizaciones();
        clock.set(TestClockConfig.F0);
        login();
    }

    @AfterEach
    void limpiar() {
        limpiarCotizaciones();
        jdbc.update("DELETE FROM version WHERE id = 9001");
        jdbc.update("DELETE FROM modelo WHERE id = 9001");
        jdbc.update("DELETE FROM cliente WHERE numero_documento IN ('50000001','50000002')");
    }

    /** F-1: sin cotizaciones, sin polizas y sin filas en secuencia. */
    protected void limpiarCotizaciones() {
        jdbc.update("DELETE FROM poliza");
        jdbc.update("DELETE FROM cotizacion");
        jdbc.update("DELETE FROM secuencia");
    }

    protected void login() throws Exception {
        token = loginComo(ANA);
    }

    protected String loginComo(String email) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"Demo2026!\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    // ---- cuerpos reutilizados (seccion 1) ----

    protected static Map<String, Object> b1() {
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

    protected static Map<String, Object> b2() {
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

    protected static Map<String, Object> b6() {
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

    protected static Map<String, Object> con(Map<String, Object> base, Object... pares) {
        Map<String, Object> m = new LinkedHashMap<>(base);
        for (int i = 0; i < pares.length; i += 2) {
            m.put((String) pares[i], pares[i + 1]);
        }
        return m;
    }

    protected static Map<String, Object> sin(Map<String, Object> base, String campo) {
        Map<String, Object> m = new LinkedHashMap<>(base);
        m.remove(campo);
        return m;
    }

    protected static String json(Map<String, Object> m) {
        return m.entrySet().stream().map(e -> "\"" + e.getKey() + "\":" + valor(e.getValue()))
            .collect(Collectors.joining(",", "{", "}"));
    }

    private static String valor(Object v) {
        if (v instanceof String s) {
            return "\"" + s + "\"";
        }
        if (v instanceof List<?> l) {
            return l.stream().map(CotizacionTestSupportBase::valor).collect(Collectors.joining(",", "[", "]"));
        }
        return String.valueOf(v);
    }

    // ---- llamadas HTTP ----

    protected ResultActions calcular(Map<String, Object> cuerpo) throws Exception {
        return mvc.perform(post("/api/cotizaciones/calcular").header("Authorization", "Bearer " + token)
            .contentType(APPLICATION_JSON).content(json(cuerpo)));
    }

    protected ResultActions guardar(Map<String, Object> cuerpo) throws Exception {
        return guardarCon(token, cuerpo);
    }

    protected ResultActions guardarCon(String tokenDe, Map<String, Object> cuerpo) throws Exception {
        return mvc.perform(post("/api/cotizaciones").header("Authorization", "Bearer " + tokenDe)
            .contentType(APPLICATION_JSON).content(json(cuerpo)));
    }

    protected ResultActions detalle(Object id) throws Exception {
        return detalleCon(token, id);
    }

    protected ResultActions detalleCon(String tokenDe, Object id) throws Exception {
        return mvc.perform(get("/api/cotizaciones/" + id).header("Authorization", "Bearer " + tokenDe));
    }

    protected ResultActions listar(String query) throws Exception {
        return mvc.perform(get("/api/cotizaciones" + query).header("Authorization", "Bearer " + token));
    }

    /** Guarda y devuelve el id de la cotizacion creada (201 esperado). */
    protected long guardarYObtenerId(Map<String, Object> cuerpo) throws Exception {
        String body = guardar(cuerpo).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    /** Texto crudo del JSON: verifica tambien los 2 decimales ("46332.00"). */
    protected void raw(ResultActions r, String fragmento) throws Exception {
        r.andExpect(content().string(containsString(fragmento)));
    }

    protected void error(ResultActions r, int http, String codigo, String campo) throws Exception {
        r.andExpect(status().is(http)).andExpect(jsonPath("$.codigo").value(codigo));
        if (campo != null) {
            r.andExpect(jsonPath("$.campo").value(campo));
        }
    }

    protected void insertarCliente(String dni, String nacimiento) {
        jdbc.update("INSERT INTO cliente (tipo_documento, numero_documento, nombre, apellido, fecha_nacimiento, "
            + "email, telefono, domicilio, codigo_postal, ubicacion_id) VALUES ('DNI', ?, 'Prueba', 'Fixture', "
            + "?::date, 'prueba@cliente.test', '11-0000-0000', 'Calle Prueba 1', '1000', 1)", dni, nacimiento);
    }

    protected void insertarVersionSinValuacion() {
        jdbc.update("INSERT INTO modelo (id, marca_id, nombre, disponible_desde) OVERRIDING SYSTEM VALUE "
            + "VALUES (9001, 2, 'Modelo de prueba', 2010)");
        jdbc.update("INSERT INTO version (id, modelo_id, nombre, valor_0km) OVERRIDING SYSTEM VALUE "
            + "VALUES (9001, 9001, 'Base', NULL)");
    }
}
