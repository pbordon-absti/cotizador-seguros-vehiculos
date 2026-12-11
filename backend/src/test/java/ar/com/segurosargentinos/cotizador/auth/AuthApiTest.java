package ar.com.segurosargentinos.cotizador.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import ar.com.segurosargentinos.cotizador.testsupport.MutableClock;
import ar.com.segurosargentinos.cotizador.testsupport.TestClockConfig;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Seccion 2 de criterios-de-aceptacion: ingreso y sesion. Fixture F-0 (reloj) y F-1 (datos iniciales). */
@ApiTest
class AuthApiTest {

    static final String PROTEGIDA = "/api/test/protegida";

    @Autowired
    MockMvc mvc;
    @Autowired
    MutableClock clock;

    @BeforeEach
    void resetClock() {
        clock.set(TestClockConfig.F0);
    }

    ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
    }

    String tokenDeAna() throws Exception {
        String body = login("ana.torres@aseguradora.test", "Demo2026!").andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    /** CA-AUT-01 */
    @Test
    void logsInWithValidCredentials() throws Exception {
        login("ana.torres@aseguradora.test", "Demo2026!")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.productor.nombre").value("Ana Torres"))
                .andExpect(jsonPath("$.expiraEn").value("2026-11-19T18:00:00-03:00"));
    }

    /** CA-AUT-02 */
    @Test
    void rejectsWrongPassword() throws Exception {
        login("ana.torres@aseguradora.test", "mala")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("LOGIN_INVALIDO"))
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos"))
                .andExpect(jsonPath("$.campo").value((Object) null));
    }

    /** CA-AUT-03: mismo codigo y mismo mensaje que CA-AUT-02. */
    @Test
    void sameMessageForUnknownUserAndBadPassword() throws Exception {
        String malaClave = login("ana.torres@aseguradora.test", "mala").andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String inexistente = login("nadie@aseguradora.test", "Demo2026!").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("LOGIN_INVALIDO"))
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos"))
                .andExpect(jsonPath("$.campo").value((Object) null))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(inexistente).isEqualTo(malaClave);
    }

    /** api.md 4: CAMPO_OBLIGATORIO (400) si falta email o password. */
    @Test
    void rejectsLoginWithoutEmailOrPassword() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content("{\"password\":\"Demo2026!\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CAMPO_OBLIGATORIO"))
                .andExpect(jsonPath("$.mensaje").value("Completá este campo"))
                .andExpect(jsonPath("$.campo").value("email"));
        mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CAMPO_OBLIGATORIO"))
                .andExpect(jsonPath("$.campo").value("password"));
    }

    /** CA-AUT-04: GET /cotizaciones (aun sin controlador: lo corta el filtro). */
    @Test
    void rejectsRequestsWithoutToken() throws Exception {
        mvc.perform(get("/api/cotizaciones"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"))
                .andExpect(jsonPath("$.mensaje").value("La sesión venció. Ingresá de nuevo"))
                .andExpect(jsonPath("$.campo").value((Object) null));
    }

    /** CA-AUT-05: el 200 se prueba contra una ruta protegida solo de test (GET /cotizaciones llega en la etapa 8). */
    @Test
    void tokenStillValidBefore8Hours() throws Exception {
        String token = tokenDeAna();
        clock.set(OffsetDateTime.parse("2026-11-19T17:59:59-03:00").toInstant());
        mvc.perform(get(PROTEGIDA).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    /** CA-AUT-06 */
    @Test
    void tokenExpiresAfter8Hours() throws Exception {
        String token = tokenDeAna();
        clock.set(OffsetDateTime.parse("2026-11-19T18:00:01-03:00").toInstant());
        mvc.perform(get("/api/cotizaciones").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"))
                .andExpect(jsonPath("$.mensaje").value("La sesión venció. Ingresá de nuevo"));
        mvc.perform(get(PROTEGIDA).header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    /** CA-AUT-07: firma alterada (se cambia un caracter del medio de la firma). */
    @Test
    void rejectsTamperedToken() throws Exception {
        String token = tokenDeAna();
        int i = token.lastIndexOf('.') + 10;
        char c = token.charAt(i) == 'A' ? 'B' : 'A';
        String alterado = token.substring(0, i) + c + token.substring(i + 1);
        mvc.perform(get("/api/cotizaciones").header("Authorization", "Bearer " + alterado))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
        mvc.perform(get(PROTEGIDA).header("Authorization", "Bearer " + alterado))
                .andExpect(status().isUnauthorized());
    }

    /** CA-AUT-08: despues del logout, el mismo token ya no vale aunque no haya vencido. */
    @Test
    void revokesTokenOnLogout() throws Exception {
        String token = tokenDeAna();
        mvc.perform(get(PROTEGIDA).header("Authorization", "Bearer " + token)).andExpect(status().isOk());
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/cotizaciones").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"))
                .andExpect(jsonPath("$.mensaje").value("La sesión venció. Ingresá de nuevo"));
        mvc.perform(get(PROTEGIDA).header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    /** CA-AUT-09 */
    @Test
    void rejectsLogoutWithoutToken() throws Exception {
        mvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }

    /** CA-AUT-10: solo se revoca el token del pedido. */
    @Test
    void logoutRevokesOnlyThatToken() throws Exception {
        String primero = tokenDeAna();
        String segundo = tokenDeAna();
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + primero))
                .andExpect(status().isNoContent());
        mvc.perform(get(PROTEGIDA).header("Authorization", "Bearer " + primero))
                .andExpect(status().isUnauthorized());
        mvc.perform(get(PROTEGIDA).header("Authorization", "Bearer " + segundo))
                .andExpect(status().isOk());
    }
}
