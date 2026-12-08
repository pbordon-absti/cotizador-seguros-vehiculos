package ar.com.segurosargentinos.cotizador.catalogo;

import static org.assertj.core.api.Assertions.assertThat;

import ar.com.segurosargentinos.cotizador.catalogo.service.CatalogoService;
import ar.com.segurosargentinos.cotizador.pricing.CalculadoraPrima;
import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * CA-PRE-06..10: tramos de edad y antiguedad, zonas, usos y planes salen de las tablas ya cargadas (no de constantes del codigo),
 * por eso son de integracion contra PostgreSQL real y no unitarios puros.
 */
@ApiTest
class TarifasCatalogoTest {

    @Autowired
    CatalogoService catalogo;

    /** CA-PRE-06: los tramos de edad cargados en la tabla dan los factores del criterio. */
    @Test
    void ageFactorBoundariesFromTable() {
        int[] edades = {18, 24, 25, 29, 30, 59, 60, 69, 70, 99};
        String[] factores = {"1.30", "1.30", "1.15", "1.15", "1.00", "1.00", "1.05", "1.05", "1.15", "1.15"};
        for (int i = 0; i < edades.length; i++) {
            assertThat(CalculadoraPrima.factorPorTramo(catalogo.tramosEdad(), edades[i]))
                .as("edad %d", edades[i]).isEqualByComparingTo(factores[i]);
        }
    }

    /** CA-PRE-07: los tramos de antiguedad cargados en la tabla dan los factores del criterio. */
    @Test
    void ageOfVehicleFactorBoundariesFromTable() {
        int[] antig = {0, 2, 3, 5, 6, 10, 11, 16};
        String[] factores = {"1.00", "1.00", "1.05", "1.05", "1.10", "1.10", "1.20", "1.20"};
        for (int i = 0; i < antig.length; i++) {
            assertThat(CalculadoraPrima.factorPorTramo(catalogo.tramosAntiguedad(), antig[i]))
                .as("antiguedad %d", antig[i]).isEqualByComparingTo(factores[i]);
        }
    }

    /** CA-PRE-08 */
    @Test
    void appliesGeoFactorByZone_C7() {
        List<String> esperados = List.of("1.20", "1.15", "1.10", "1.05", "1.10", "1.00", "0.95");
        for (int i = 0; i < 7; i++) {
            assertThat(catalogo.factorZona("ZONA_" + (i + 1))).isEqualByComparingTo(esperados.get(i));
        }
    }

    /** CA-PRE-09 */
    @Test
    void appliesUseFactor() {
        List<String> usos = List.of("PARTICULAR", "AGRICOLA", "COMERCIAL", "TRANSPORTE_CARGA", "DELIVERY",
            "TRANSPORTE_PASAJEROS", "TAXI_REMIS");
        List<String> esperados = List.of("1.00", "1.05", "1.10", "1.25", "1.30", "1.35", "1.40");
        for (int i = 0; i < usos.size(); i++) {
            BigDecimal f = catalogo.factorUso(usos.get(i)).orElseThrow();
            assertThat(f).as(usos.get(i)).isEqualByComparingTo(esperados.get(i));
        }
    }

    /** CA-PRE-10 */
    @Test
    void appliesPlanRate() {
        assertThat(catalogo.plan("RC").orElseThrow().tasaMensual()).isEqualByComparingTo("0.0010");
        assertThat(catalogo.plan("TERCEROS_COMPLETO").orElseThrow().tasaMensual()).isEqualByComparingTo("0.0025");
        assertThat(catalogo.plan("TODO_RIESGO").orElseThrow().tasaMensual()).isEqualByComparingTo("0.0045");
    }
}
