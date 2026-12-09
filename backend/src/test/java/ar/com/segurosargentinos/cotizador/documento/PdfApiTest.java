package ar.com.segurosargentinos.cotizador.documento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.cotizacion.CotizacionTestSupportBase;
import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import org.springframework.test.web.servlet.ResultActions;

/** CA-PDF-01 a 08 (HU-22): PDF de cotizacion y de poliza. */
@ApiTest
class PdfApiTest extends CotizacionTestSupportBase {

    private static final String DIEGO = "diego.sosa@aseguradora.test";

    ResultActions pdfCotizacion(String tokenDe, Object id) throws Exception {
        return mvc.perform(get("/api/cotizaciones/" + id + "/pdf").header("Authorization", "Bearer " + tokenDe));
    }

    ResultActions pdfPoliza(String tokenDe, Object id) throws Exception {
        return mvc.perform(get("/api/polizas/" + id + "/pdf").header("Authorization", "Bearer " + tokenDe));
    }

    /** Emite la poliza de la cotizacion y devuelve su id. */
    long emitir(long cotizacionId) throws Exception {
        mvc.perform(post("/api/cotizaciones/" + cotizacionId + "/poliza")
                .header("Authorization", "Bearer " + token).contentType(APPLICATION_JSON)
                .content("{\"fechaInicio\":\"2026-11-20\"}"))
            .andExpect(status().isCreated());
        return jdbc.queryForObject("SELECT id FROM poliza", Long.class);
    }

    /** Texto del PDF con los espacios (incluidos los no-break) normalizados. */
    static String texto(ResultActions r) throws Exception {
        byte[] bytes = r.andReturn().getResponse().getContentAsByteArray();
        PdfReader reader = new PdfReader(bytes);
        try {
            PdfTextExtractor extractor = new PdfTextExtractor(reader);
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i <= reader.getNumberOfPages(); i++) {
                sb.append(extractor.getTextFromPage(i)).append(' ');
            }
            return sb.toString().replaceAll("[\\s\\u00A0]+", " ");
        } finally {
            reader.close();
        }
    }

    /** CA-PDF-01 */
    @Test
    void downloadsQuotePdf_PD1() throws Exception {
        long id = guardarYObtenerId(b1());
        ResultActions r = pdfCotizacion(token, id).andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "application/pdf"))
            .andExpect(header().string("Content-Disposition", "attachment; filename=\"COT-2026-000001.pdf\""));
        byte[] cuerpo = r.andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(cuerpo, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
    }

    /** CA-PDF-02 */
    @Test
    void quotePdfHasDetailData_PD2() throws Exception {
        long id = guardarYObtenerId(b1());
        String t = texto(pdfCotizacion(token, id).andExpect(status().isOk()));
        assertThat(t).contains("Seguros Argentinos S.A.", "COT-2026-000001", "Calculada", "Lucía Fernández",
            "Volkswagen", "Gol", "Terceros completo", "$ 10.800.000,00", "$ 46.332,00", "$ 9.729,72",
            "$ 56.061,72", "Base del plan", "Factor geográfico", "Factor de uso", "Factor de antigüedad",
            "Factor de edad");
    }

    /** CA-PDF-03 */
    @Test
    void expiredQuotePdfShowsState_PD1() throws Exception {
        long id = guardarYObtenerId(b1());
        clock.set(OffsetDateTime.parse("2026-12-05T10:00:00-03:00").toInstant());
        login();
        String t = texto(pdfCotizacion(token, id).andExpect(status().isOk()));
        assertThat(t).contains("Vencida");
    }

    /** CA-PDF-04 */
    @Test
    void downloadsPolicyPdf_PD1() throws Exception {
        long polizaId = emitir(guardarYObtenerId(b1()));
        pdfPoliza(token, polizaId).andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "application/pdf"))
            .andExpect(header().string("Content-Disposition", "attachment; filename=\"POL-2026-000001.pdf\""));
    }

    /** CA-PDF-05 */
    @Test
    void policyPdfHasDetailData_PD2() throws Exception {
        long polizaId = emitir(guardarYObtenerId(b1()));
        String t = texto(pdfPoliza(token, polizaId).andExpect(status().isOk()));
        assertThat(t).contains("POL-2026-000001", "Activa", "20/11/2026", "20/11/2027", "COT-2026-000001",
            "$ 46.332,00", "$ 9.729,72", "$ 56.061,72");
    }

    /** CA-PDF-06 */
    @Test
    void pdfOfOthersOrMissingIs404_PD3() throws Exception {
        long id = guardarYObtenerId(b1());
        long polizaId = emitir(id);
        String diego = loginComo(DIEGO);
        pdfCotizacion(diego, id).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("COTIZACION_NO_ENCONTRADA"));
        pdfPoliza(diego, polizaId).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("POLIZA_NO_ENCONTRADA"));
        pdfCotizacion(token, 999).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("COTIZACION_NO_ENCONTRADA"));
        pdfPoliza(token, 999).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("POLIZA_NO_ENCONTRADA"));
        pdfCotizacion(token, "abc").andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("COTIZACION_NO_ENCONTRADA"));
        pdfPoliza(token, "abc").andExpect(status().isNotFound())
            .andExpect(jsonPath("$.codigo").value("POLIZA_NO_ENCONTRADA"));
    }

    /** CA-PDF-07 */
    @Test
    void pdfRequiresToken_PD3() throws Exception {
        mvc.perform(get("/api/cotizaciones/1/pdf")).andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
        mvc.perform(get("/api/polizas/1/pdf")).andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }

    /** El navegador (otro origen) debe poder leer el nombre del archivo. */
    @Test
    void exposesContentDispositionToBrowser_PD1() throws Exception {
        long id = guardarYObtenerId(b1());
        long polizaId = emitir(id);
        mvc.perform(get("/api/cotizaciones/" + id + "/pdf").header("Authorization", "Bearer " + token)
                .header("Origin", "http://localhost:4200"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Expose-Headers",
                org.hamcrest.Matchers.containsString("Content-Disposition")));
        mvc.perform(get("/api/polizas/" + polizaId + "/pdf").header("Authorization", "Bearer " + token)
                .header("Origin", "http://localhost:4200"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Expose-Headers",
                org.hamcrest.Matchers.containsString("Content-Disposition")));
    }

    /** CA-PDF-08 */
    @Test
    void pdfChangesNothing_PD4() throws Exception {
        long id = guardarYObtenerId(b1());
        long secuenciasAntes = jdbc.queryForObject("SELECT COUNT(*) FROM secuencia", Long.class);
        pdfCotizacion(token, id).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT estado FROM cotizacion WHERE id = ?", String.class, id))
            .isEqualTo("CALCULATED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM poliza", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM secuencia", Long.class)).isEqualTo(secuenciasAntes);
    }
}
