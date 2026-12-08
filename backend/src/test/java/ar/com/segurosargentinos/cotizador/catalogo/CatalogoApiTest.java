package ar.com.segurosargentinos.cotizador.catalogo;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import ar.com.segurosargentinos.cotizador.testsupport.MutableClock;
import ar.com.segurosargentinos.cotizador.testsupport.TestClockConfig;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Seccion CA-CAT: catalogo en cascada (HU-03). */
@ApiTest
class CatalogoApiTest {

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

    ResultActions pedir(String url) throws Exception {
        return mvc.perform(get(url).header("Authorization", "Bearer " + token));
    }

    void paramInvalido(ResultActions r, String campo) throws Exception {
        r.andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"))
            .andExpect(jsonPath("$.campo").value(campo));
    }

    /** CA-CAT-01 */
    @Test
    void listsBrandsOfTypeForYear_V4() throws Exception {
        pedir("/api/catalogo/marcas?tipo=AUTO&anio=2017")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].nombre").value("Toyota"))
            .andExpect(jsonPath("$[1].nombre").value("Volkswagen"))
            .andExpect(jsonPath("$[2].nombre").value("Fiat"));
    }

    /** CA-CAT-02 */
    @Test
    void hidesModelNotYetAvailable_V4() throws Exception {
        pedir("/api/catalogo/modelos?tipo=AUTO&anio=2017&marcaId=2")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].nombre").value("Gol"));
    }

    /** CA-CAT-03 */
    @Test
    void showsModelFromItsFirstYear_V4() throws Exception {
        pedir("/api/catalogo/modelos?tipo=AUTO&anio=2018&marcaId=2")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].nombre").value("Gol"))
            .andExpect(jsonPath("$[1].nombre").value("Polo"));
    }

    /** CA-CAT-04 */
    @Test
    void hidesMaverickBefore2022_V4() throws Exception {
        pedir("/api/catalogo/modelos?tipo=CAMIONETA&anio=2021&marcaId=8")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].nombre").value("Ranger"));
    }

    /** CA-CAT-05 */
    @Test
    void showsMaverickFrom2022_V4() throws Exception {
        pedir("/api/catalogo/modelos?tipo=CAMIONETA&anio=2022&marcaId=8")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].nombre").value("Ranger"))
            .andExpect(jsonPath("$[1].nombre").value("Maverick"));
    }

    /** CA-CAT-06 */
    @Test
    void listsMotoBrands_V4() throws Exception {
        pedir("/api/catalogo/marcas?tipo=MOTO&anio=2010")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].nombre").value("Honda"))
            .andExpect(jsonPath("$[1].nombre").value("Yamaha"))
            .andExpect(jsonPath("$[2].nombre").value("Motomel"));
    }

    /** CA-CAT-07 */
    @Test
    void rejectsYearOutsideRange_V3() throws Exception {
        paramInvalido(pedir("/api/catalogo/marcas?tipo=AUTO&anio=2009"), "anio");
        paramInvalido(pedir("/api/catalogo/marcas?tipo=AUTO&anio=2027"), "anio");
    }

    /** CA-CAT-08 */
    @Test
    void acceptsRangeLimits_V3() throws Exception {
        pedir("/api/catalogo/marcas?tipo=AUTO&anio=2010").andExpect(status().isOk());
        pedir("/api/catalogo/marcas?tipo=AUTO&anio=2026").andExpect(status().isOk());
    }

    /** CA-CAT-09 */
    @Test
    void rejectsUnknownVehicleType_V1() throws Exception {
        paramInvalido(pedir("/api/catalogo/marcas?tipo=BICICLETA&anio=2018"), "tipo");
    }

    /** CA-CAT-10 */
    @Test
    void allowedUsesForAuto_V5() throws Exception {
        usos("AUTO", "PARTICULAR", "COMERCIAL", "TAXI_REMIS", "DELIVERY");
    }

    /** CA-CAT-11 */
    @Test
    void allowedUsesForMoto_V5() throws Exception {
        usos("MOTO", "PARTICULAR", "COMERCIAL", "DELIVERY");
    }

    /** CA-CAT-12 */
    @Test
    void allowedUsesForPickup_V5() throws Exception {
        usos("CAMIONETA", "PARTICULAR", "COMERCIAL", "TRANSPORTE_CARGA", "AGRICOLA", "DELIVERY");
    }

    /** CA-CAT-13 */
    @Test
    void allowedUsesForTruck_V5() throws Exception {
        usos("CAMION", "PARTICULAR", "COMERCIAL", "TRANSPORTE_CARGA", "TRANSPORTE_PASAJEROS", "AGRICOLA");
    }

    private void usos(String tipo, String... codigos) throws Exception {
        ResultActions r = pedir("/api/catalogo/usos?tipo=" + tipo)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(codigos.length));
        for (int i = 0; i < codigos.length; i++) {
            r.andExpect(jsonPath("$[" + i + "].codigo").value(codigos[i]));
        }
        r.andExpect(jsonPath("$[0].factor").doesNotExist());
    }

    /** CA-CAT-14 */
    @Test
    void listsThreePlans_P2() throws Exception {
        pedir("/api/catalogo/planes")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].codigo").value("RC"))
            .andExpect(jsonPath("$[0].nombre").value("RC — Responsabilidad civil"))
            .andExpect(jsonPath("$[0].descripcion").value("Daños a terceros"))
            .andExpect(jsonPath("$[1].codigo").value("TERCEROS_COMPLETO"))
            .andExpect(jsonPath("$[1].nombre").value("Terceros completo"))
            .andExpect(jsonPath("$[1].descripcion").value(
                "RC + robo e incendio totales y parciales + destrucción total + granizo + cristales"))
            .andExpect(jsonPath("$[2].codigo").value("TODO_RIESGO"))
            .andExpect(jsonPath("$[2].nombre").value("Todo riesgo"))
            .andExpect(jsonPath("$[2].descripcion").value(
                "Terceros completo + daños parciales al propio vehículo"))
            .andExpect(jsonPath("$[0].tasa").doesNotExist())
            .andExpect(jsonPath("$[0].tasaMensual").doesNotExist())
            .andExpect(jsonPath("$[0].factor").doesNotExist());
    }

    private static final String[] COBERTURAS = {"RESPONSABILIDAD_CIVIL", "ROBO_HURTO", "INCENDIO",
        "DESTRUCCION_TOTAL", "GRANIZO", "CRISTALES", "DANOS_PARCIALES_PROPIO"};

    /** CA-CAT-17 */
    @Test
    void listsCoverageMatrix_P5() throws Exception {
        int[] incluidas = {1, 6, 7};
        ResultActions r = pedir("/api/catalogo/planes").andExpect(status().isOk());
        for (int p = 0; p < 3; p++) {
            r.andExpect(jsonPath("$[" + p + "].coberturas.length()").value(7));
            for (int c = 0; c < 7; c++) {
                String base = "$[" + p + "].coberturas[" + c + "]";
                r.andExpect(jsonPath(base + ".codigo").value(COBERTURAS[c]))
                    .andExpect(jsonPath(base + ".incluida").value(c < incluidas[p]));
            }
        }
    }

    /** CA-CAT-18 */
    @Test
    void coverageHasCodeNameAndDescription_P5() throws Exception {
        ResultActions r = pedir("/api/catalogo/planes").andExpect(status().isOk());
        for (int p = 0; p < 3; p++) {
            for (int c = 0; c < 7; c++) {
                String base = "$[" + p + "].coberturas[" + c + "]";
                r.andExpect(jsonPath(base + ".codigo").isNotEmpty())
                    .andExpect(jsonPath(base + ".nombre").isNotEmpty())
                    .andExpect(jsonPath(base + ".descripcion").isNotEmpty());
            }
        }
    }

    /** CA-CAT-15 */
    @Test
    void listsVersionsOfModel_V4() throws Exception {
        pedir("/api/catalogo/versiones?modeloId=3")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(31))
            .andExpect(jsonPath("$[0].nombre").value("Base"))
            .andExpect(jsonPath("$[1].id").value(32))
            .andExpect(jsonPath("$[1].nombre").value("Full"))
            .andExpect(jsonPath("$[0].valor0km").doesNotExist());
    }

    /** CA-CAT-16 */
    @Test
    void rejectsUnknownModel() throws Exception {
        pedir("/api/catalogo/versiones?modeloId=999")
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("MODELO_NO_ENCONTRADO"));
    }

    @Test
    void rejectsMissingParams_V1() throws Exception {
        paramInvalido(pedir("/api/catalogo/marcas?anio=2018"), "tipo");
        paramInvalido(pedir("/api/catalogo/marcas?tipo=AUTO"), "anio");
        paramInvalido(pedir("/api/catalogo/marcas?tipo=AUTO&anio=abc"), "anio");
        paramInvalido(pedir("/api/catalogo/modelos?tipo=AUTO&anio=2018"), "marcaId");
        paramInvalido(pedir("/api/catalogo/versiones"), "modeloId");
        paramInvalido(pedir("/api/catalogo/usos"), "tipo");
    }

    @Test
    void requiresAuthentication_D11() throws Exception {
        mvc.perform(get("/api/catalogo/planes"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }
}
