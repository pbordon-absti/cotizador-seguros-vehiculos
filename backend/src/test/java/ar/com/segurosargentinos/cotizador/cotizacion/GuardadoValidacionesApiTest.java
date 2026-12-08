package ar.com.segurosargentinos.cotizador.cotizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;

/**
 * Seccion 6 de criterios-de-aceptacion.md sobre la segunda ruta: POST /api/cotizaciones (guardar). Mismos
 * criterios y mismos nombres que en {@link CalculoApiTest}: el resultado debe ser identico (201 en vez de 200).
 */
@ApiTest
class GuardadoValidacionesApiTest extends ValidacionesCotizacionBase {

    @Override
    ResultActions enviar(Map<String, Object> cuerpo) throws Exception {
        return guardar(cuerpo);
    }

    @Override
    ResultMatcher exito() {
        return status().isCreated();
    }

    /** Un pedido rechazado no guarda nada ni consume numero (backend.md 6: sin huecos). */
    @Test
    void rejectedSaveStoresNothingAndKeepsSequence() throws Exception {
        error(guardar(con(b1(), "patente", "AB1234")), 400, "PATENTE_INVALIDA", "patente");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cotizacion", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM secuencia", Long.class)).isZero();
    }
}
