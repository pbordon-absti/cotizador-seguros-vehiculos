package ar.com.segurosargentinos.cotizador.cliente;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import ar.com.segurosargentinos.cotizador.testsupport.MutableClock;
import ar.com.segurosargentinos.cotizador.testsupport.TestClockConfig;
import com.jayway.jsonpath.JsonPath;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Seccion CA-CLI: busqueda de cliente por documento (HU-02). */
@ApiTest
class ClienteApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    MutableClock clock;

    String token;

    @BeforeEach
    void setUp() throws Exception {
        clock.set(TestClockConfig.F0);
        String body = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"Demo2026!\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        token = JsonPath.read(body, "$.token");
    }

    ResultActions buscar(String tipo, String numero) throws Exception {
        return mvc.perform(get("/api/clientes").param("tipoDocumento", tipo).param("numero", numero)
            .header("Authorization", "Bearer " + token));
    }

    void esDocumentoInvalido(ResultActions r) throws Exception {
        r.andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("DOCUMENTO_INVALIDO"))
            .andExpect(jsonPath("$.mensaje").value("El número de documento no es válido"))
            .andExpect(jsonPath("$.campo").value("numero"));
    }

    /** CA-CLI-01 */
    @Test
    void findsExistingClient_C1() throws Exception {
        buscar("DNI", "30123456")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.tipoDocumento").value("DNI"))
            .andExpect(jsonPath("$.numeroDocumento").value("30123456"))
            .andExpect(jsonPath("$.nombre").value("Lucía"))
            .andExpect(jsonPath("$.apellido").value("Fernández"))
            .andExpect(jsonPath("$.razonSocial").value((Object) null))
            .andExpect(jsonPath("$.fechaNacimiento").value("2004-03-15"))
            .andExpect(jsonPath("$.edad").value(22))
            .andExpect(jsonPath("$.localidad").value("CABA"))
            .andExpect(jsonPath("$.provincia").value("CABA"))
            .andExpect(jsonPath("$.zona").value("ZONA_1"))
            .andExpect(jsonPath("$.email").exists())
            .andExpect(jsonPath("$.ubicacionId").doesNotExist());
    }

    /** CA-CLI-02 */
    @Test
    void rejectsUnknownClient_C1() throws Exception {
        buscar("DNI", "99999999")
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("CLIENTE_NO_ENCONTRADO"))
            .andExpect(jsonPath("$.mensaje").value("Cliente no encontrado"));
    }

    /** CA-CLI-03 */
    @Test
    void cuitIdentifiesCompany_C2() throws Exception {
        buscar("CUIT", "30-71234567-1")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.razonSocial").value("Transportes del Litoral S.A."))
            .andExpect(jsonPath("$.nombre").value((Object) null))
            .andExpect(jsonPath("$.fechaNacimiento").value((Object) null))
            .andExpect(jsonPath("$.edad").value((Object) null))
            .andExpect(jsonPath("$.zona").value("ZONA_5"));
    }

    /** CA-CLI-04 */
    @Test
    void dniTypeRejectsCuitNumber_C2() throws Exception {
        esDocumentoInvalido(buscar("DNI", "30712345671"));
    }

    /** CA-CLI-05 */
    @Test
    void acceptsDniOf7Digits_C3() throws Exception {
        buscar("DNI", "8765432")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Jorge"))
            .andExpect(jsonPath("$.apellido").value("Pereyra"))
            .andExpect(jsonPath("$.edad").value(72));
    }

    /** CA-CLI-06 */
    @Test
    void rejectsDniOf6Digits_C3() throws Exception {
        esDocumentoInvalido(buscar("DNI", "123456"));
    }

    /** CA-CLI-07 */
    @Test
    void rejectsDniOf9Digits_C3() throws Exception {
        esDocumentoInvalido(buscar("DNI", "123456789"));
    }

    /** CA-CLI-08 */
    @Test
    void rejectsNonNumericDni_C3() throws Exception {
        esDocumentoInvalido(buscar("DNI", "12A45678"));
    }

    /** CA-CLI-09 */
    @Test
    void acceptsCuitWithoutDashes_C4() throws Exception {
        buscar("CUIT", "30712345671")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.razonSocial").value("Transportes del Litoral S.A."))
            .andExpect(jsonPath("$.numeroDocumento").value("30712345671"));
    }

    /** CA-CLI-10 */
    @Test
    void rejectsCuitWithBadCheckDigit_C4() throws Exception {
        esDocumentoInvalido(buscar("CUIT", "30-71234567-2"));
    }

    /** CA-CLI-11 */
    @Test
    void rejectsCuitOf10Digits_C4() throws Exception {
        esDocumentoInvalido(buscar("CUIT", "30-7123456-1"));
    }

    /** CA-CLI-12 */
    @Test
    void acceptsSecondSeedCuit_C4() throws Exception {
        buscar("CUIT", "30-70987654-2")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.razonSocial").value("Agro Pampa S.R.L."))
            .andExpect(jsonPath("$.zona").value("ZONA_3"));
    }

    /** CA-CLI-13 */
    @Test
    void zoneComesFromClientLocality_C7() throws Exception {
        buscar("DNI", "35987654")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Martín"))
            .andExpect(jsonPath("$.apellido").value("Gómez"))
            .andExpect(jsonPath("$.localidad").value("Quilmes"))
            .andExpect(jsonPath("$.provincia").value("Buenos Aires"))
            .andExpect(jsonPath("$.zona").value("ZONA_2"));
    }

    /** CA-CLI-14 */
    @Test
    void ageIsCompletedYearsBeforeBirthday() throws Exception {
        clock.set(OffsetDateTime.parse("2026-03-14T10:00:00-03:00").toInstant());
        buscar("DNI", "30123456").andExpect(status().isOk()).andExpect(jsonPath("$.edad").value(21));
    }

    /** CA-CLI-15 */
    @Test
    void ageOnBirthday() throws Exception {
        clock.set(OffsetDateTime.parse("2026-03-15T10:00:00-03:00").toInstant());
        buscar("DNI", "30123456").andExpect(status().isOk()).andExpect(jsonPath("$.edad").value(22));
    }

    /** CA-CLI-16 */
    @Test
    void noEndpointModifiesClient_C6() throws Exception {
        for (String ruta : new String[] {"/api/clientes", "/api/clientes/1"}) {
            for (MockHttpServletRequestBuilder b : new MockHttpServletRequestBuilder[] {
                put(ruta), patch(ruta), post(ruta), delete(ruta)}) {
                int s = mvc.perform(b.header("Authorization", "Bearer " + token).contentType(APPLICATION_JSON)
                    .content("{}")).andReturn().getResponse().getStatus();
                if (s >= 200 && s < 300) {
                    throw new AssertionError("Status 2xx en " + ruta + ": " + s);
                }
            }
        }
    }

    /** api.md 4: CAMPO_OBLIGATORIO. */
    @Test
    void rejectsMissingParameter() throws Exception {
        mvc.perform(get("/api/clientes").param("tipoDocumento", "DNI").header("Authorization", "Bearer " + token))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("CAMPO_OBLIGATORIO"))
            .andExpect(jsonPath("$.mensaje").value("Completá este campo"))
            .andExpect(jsonPath("$.campo").value("numero"));
        mvc.perform(get("/api/clientes").param("numero", "30123456").header("Authorization", "Bearer " + token))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("CAMPO_OBLIGATORIO"))
            .andExpect(jsonPath("$.campo").value("tipoDocumento"));
    }

    /** api.md 4: PARAMETRO_INVALIDO. */
    @Test
    void rejectsUnknownDocumentType() throws Exception {
        buscar("PASAPORTE", "30123456")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"))
            .andExpect(jsonPath("$.campo").value("tipoDocumento"));
    }

    /** CA-AUT-04 aplicado a /clientes. */
    @Test
    void rejectsClientSearchWithoutToken() throws Exception {
        mvc.perform(get("/api/clientes").param("tipoDocumento", "DNI").param("numero", "30123456"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }
}
