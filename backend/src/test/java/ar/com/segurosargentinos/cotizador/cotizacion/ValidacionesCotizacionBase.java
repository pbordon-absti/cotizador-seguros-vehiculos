package ar.com.segurosargentinos.cotizador.cotizacion;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;

/**
 * Seccion 6 de criterios-de-aceptacion.md (CA-VAL-11 a CA-VAL-36): "se prueban sobre ambas rutas, el resultado
 * debe ser identico". Cada subclase fija la ruta ({@link #enviar}) y el HTTP de exito; los metodos de prueba
 * (con el nombre de la columna Prueba) se heredan y corren una vez por ruta.
 */
abstract class ValidacionesCotizacionBase extends CotizacionTestSupportBase {

    static final String MSG_RANGO = "La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000";

    /** Envia el pedido a la ruta bajo prueba (calcular o guardar). */
    abstract ResultActions enviar(Map<String, Object> cuerpo) throws Exception;

    /** 200 en calcular, 201 en guardar. */
    abstract ResultMatcher exito();

    /** CA-VAL-11 */
    @Test
    void rejectsUnderageClient_C5() throws Exception {
        insertarCliente("50000001", "2008-11-20");
        enviar(con(b1(), "numeroDocumento", "50000001")).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("CLIENTE_MENOR_DE_EDAD"))
            .andExpect(jsonPath("$.mensaje").value("El cliente debe ser mayor de 18 años"));
    }

    /** CA-VAL-12 */
    @Test
    void acceptsClientTurning18Today_C5() throws Exception {
        insertarCliente("50000002", "2008-11-19");
        enviar(con(b1(), "numeroDocumento", "50000002")).andExpect(exito())
            .andExpect(jsonPath("$.desglose[4].factor").value(1.30));
    }

    /** CA-VAL-13 */
    @Test
    void acceptsClientTurning18Yesterday_C5() throws Exception {
        clock.set(OffsetDateTime.parse("2026-11-20T10:00:00-03:00").toInstant());
        login(); // el token de setUp (emitido el 19/11) ya vencio con la sesion de 8 h
        insertarCliente("50000001", "2008-11-20");
        enviar(con(b1(), "numeroDocumento", "50000001")).andExpect(exito());
    }

    /** CA-VAL-14 */
    @Test
    void rejectsUnknownClientOnQuote_C1() throws Exception {
        error(enviar(con(b1(), "numeroDocumento", "99999999")), 404, "CLIENTE_NO_ENCONTRADO", null);
    }

    /** CA-VAL-15 */
    @Test
    void rejectsYearBefore2010_V3() throws Exception {
        error(enviar(con(b1(), "anioFabricacion", 2009)), 400, "PARAMETRO_INVALIDO", "anioFabricacion");
    }

    /** CA-VAL-16 */
    @Test
    void rejectsFutureYear_V3() throws Exception {
        error(enviar(con(b1(), "anioFabricacion", 2027)), 400, "PARAMETRO_INVALIDO", "anioFabricacion");
    }

    /** CA-VAL-17: la suma se ajusta a la sugerida de la version 11 en 2010 (rango 5.280.000 a 7.920.000). */
    @Test
    void acceptsYear2010_V3() throws Exception {
        enviar(con(b1(), "versionId", 11, "anioFabricacion", 2010, "sumaAsegurada", 6600000))
            .andExpect(exito());
    }

    /** CA-VAL-18 */
    @Test
    void rejectsUnknownVehicleTypeOnQuote_V1() throws Exception {
        error(enviar(con(b1(), "tipoVehiculo", "BICICLETA")), 400, "PARAMETRO_INVALIDO", "tipoVehiculo");
    }

    /** CA-VAL-19 */
    @Test
    void rejectsVersionOfAnotherType_V4() throws Exception {
        error(enviar(con(b1(), "tipoVehiculo", "MOTO")), 400, "PARAMETRO_INVALIDO", "versionId");
    }

    /** CA-VAL-20 */
    @Test
    void rejectsModelNotAvailableOnQuote_V4() throws Exception {
        error(enviar(con(b1(), "versionId", 41, "anioFabricacion", 2017)), 400, "PARAMETRO_INVALIDO",
            "anioFabricacion");
    }

    /** CA-VAL-21 */
    @Test
    void rejectsUseNotAllowedForType_V5() throws Exception {
        error(enviar(con(b6(), "tipoUso", "TAXI_REMIS")), 400, "PARAMETRO_INVALIDO", "tipoUso");
    }

    /** CA-VAL-22 */
    @Test
    void rejectsPlateWithTwoLetters_V6() throws Exception {
        enviar(con(b1(), "patente", "AB1234")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("PATENTE_INVALIDA"))
            .andExpect(jsonPath("$.mensaje").value("La patente debe tener el formato ABC123"))
            .andExpect(jsonPath("$.campo").value("patente"));
    }

    /** CA-VAL-23 */
    @Test
    void rejectsMercosurPlate_V6() throws Exception {
        error(enviar(con(b1(), "patente", "AB123CD")), 400, "PATENTE_INVALIDA", "patente");
    }

    /** CA-VAL-24 */
    @Test
    void rejectsShortPlate_V6() throws Exception {
        error(enviar(con(b1(), "patente", "ABC12")), 400, "PATENTE_INVALIDA", "patente");
    }

    /** CA-VAL-25 */
    @Test
    void storesPlateUppercase_V6() throws Exception {
        enviar(con(b1(), "patente", "abc123")).andExpect(exito())
            .andExpect(jsonPath("$.vehiculo.patente").value("ABC123"));
    }

    /** CA-VAL-26 */
    @Test
    void acceptsSumAtBothLimits_S5() throws Exception {
        enviar(con(b1(), "sumaAsegurada", 8640000)).andExpect(exito());
        enviar(con(b1(), "sumaAsegurada", 12960000)).andExpect(exito());
    }

    /** CA-VAL-27 */
    @Test
    void rejectsSumBelowMinimum_S5() throws Exception {
        enviar(con(b1(), "sumaAsegurada", 8639999)).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("SUMA_FUERA_DE_RANGO"))
            .andExpect(jsonPath("$.mensaje").value(MSG_RANGO))
            .andExpect(jsonPath("$.campo").value("sumaAsegurada"));
    }

    /** CA-VAL-28 */
    @Test
    void rejectsSumAboveMaximum_S5() throws Exception {
        enviar(con(b1(), "sumaAsegurada", 12960001)).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("SUMA_FUERA_DE_RANGO"))
            .andExpect(jsonPath("$.mensaje").value(MSG_RANGO));
    }

    /** PEN-53 / DEC-060: la suma asegurada admite como maximo 2 decimales; con mas se rechaza sin redondear. */
    @Test
    void rejectsInsuredSumWithMoreThanTwoDecimals_DEC060() throws Exception {
        error(enviar(con(b1(), "sumaAsegurada", new BigDecimal("8639999.995"))), 400,
            "PARAMETRO_INVALIDO", "sumaAsegurada");
        error(enviar(con(b1(), "sumaAsegurada", new BigDecimal("10800000.001"))), 400,
            "PARAMETRO_INVALIDO", "sumaAsegurada");
    }

    /** DEC-060: dos decimales (y ceros de mas) siguen siendo validos. */
    @Test
    void acceptsInsuredSumWithTwoDecimals_DEC060() throws Exception {
        enviar(con(b1(), "sumaAsegurada", new BigDecimal("10800000.50"))).andExpect(exito());
        enviar(con(b1(), "sumaAsegurada", new BigDecimal("10800000.500"))).andExpect(exito());
    }

    /** CA-VAL-29 */
    @Test
    void rejectsQuoteWhenNoValuation_S6() throws Exception {
        insertarVersionSinValuacion();
        enviar(con(b1(), "versionId", 9001)).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("SIN_VALUACION"))
            .andExpect(jsonPath("$.mensaje").value("No hay valuación disponible para este vehículo"));
    }

    /** CA-VAL-30 */
    @Test
    void rejectsUnknownPlan_P1() throws Exception {
        error(enviar(con(b1(), "plan", "PLATINO")), 400, "PARAMETRO_INVALIDO", "plan");
    }

    /** CA-VAL-31 */
    @Test
    void requiresExactlyOnePlan_P1() throws Exception {
        enviar(sin(b1(), "plan")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("CAMPO_OBLIGATORIO"))
            .andExpect(jsonPath("$.mensaje").value("Completá este campo"))
            .andExpect(jsonPath("$.campo").value("plan"));
    }

    /** CA-VAL-32 */
    @Test
    void requiresPlate() throws Exception {
        error(enviar(sin(b1(), "patente")), 400, "CAMPO_OBLIGATORIO", "patente");
    }

    /** CA-VAL-33 */
    @Test
    void requiresInsuredSum() throws Exception {
        error(enviar(sin(b1(), "sumaAsegurada")), 400, "CAMPO_OBLIGATORIO", "sumaAsegurada");
    }

    /** CA-VAL-34 */
    @Test
    void validationOrderDocumentFirst() throws Exception {
        error(enviar(con(b1(), "numeroDocumento", "123456", "patente", "AB1234")), 400, "DOCUMENTO_INVALIDO",
            null);
    }

    /** CA-VAL-35 */
    @Test
    void validationOrderAgeBeforeYear() throws Exception {
        insertarCliente("50000001", "2008-11-20");
        error(enviar(con(b1(), "numeroDocumento", "50000001", "anioFabricacion", 2009)), 422,
            "CLIENTE_MENOR_DE_EDAD", null);
    }

    /** CA-VAL-36 */
    @Test
    void validationOrderPlateBeforeSum() throws Exception {
        error(enviar(con(b1(), "patente", "AB1234", "sumaAsegurada", 1)), 400, "PATENTE_INVALIDA", null);
    }
}
