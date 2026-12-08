package ar.com.segurosargentinos.cotizador.pricing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unitarios de pricing, sin Spring ni base. Los tramos se pasan como datos (los mismos de datos-iniciales.md);
 * que la tabla cargada coincida se verifica en TarifasCatalogoTest.
 */
class CalculadoraPrimaTest {

    static final List<Tramo> EDAD = List.of(
        new Tramo(18, 24, bd("1.30")), new Tramo(25, 29, bd("1.15")), new Tramo(30, 59, bd("1.00")),
        new Tramo(60, 69, bd("1.05")), new Tramo(70, null, bd("1.15")));
    static final List<Tramo> ANTIGUEDAD = List.of(
        new Tramo(0, 2, bd("1.00")), new Tramo(3, 5, bd("1.05")), new Tramo(6, 10, bd("1.10")),
        new Tramo(11, null, bd("1.20")));

    static BigDecimal bd(String v) {
        return new BigDecimal(v);
    }

    /** CA-PRE-05 */
    @Test
    void roundsHalfUpAtTwoDecimals() {
        assertThat(CalculadoraPrima.round2(bd("0.005"))).isEqualByComparingTo("0.01");
        assertThat(CalculadoraPrima.round2(bd("0.0049"))).isEqualByComparingTo("0.00");
        assertThat(CalculadoraPrima.round2(bd("2.675"))).isEqualByComparingTo("2.68");
        assertThat(CalculadoraPrima.round2(bd("13421.3625"))).isEqualByComparingTo("13421.36");
    }

    /** CA-PRE-06 */
    @Test
    void ageFactorBoundaries() {
        int[] edades = {18, 24, 25, 29, 30, 59, 60, 69, 70, 99};
        String[] factores = {"1.30", "1.30", "1.15", "1.15", "1.00", "1.00", "1.05", "1.05", "1.15", "1.15"};
        for (int i = 0; i < edades.length; i++) {
            assertThat(CalculadoraPrima.factorPorTramo(EDAD, edades[i]))
                .as("edad %d", edades[i]).isEqualByComparingTo(factores[i]);
        }
    }

    /** CA-PRE-07 */
    @Test
    void ageOfVehicleFactorBoundaries() {
        int[] antig = {0, 2, 3, 5, 6, 10, 11, 16};
        String[] factores = {"1.00", "1.00", "1.05", "1.05", "1.10", "1.10", "1.20", "1.20"};
        for (int i = 0; i < antig.length; i++) {
            assertThat(CalculadoraPrima.factorPorTramo(ANTIGUEDAD, antig[i]))
                .as("antiguedad %d", antig[i]).isEqualByComparingTo(factores[i]);
        }
    }

    @Test
    void failsWhenNoBracketCoversTheValue() {
        assertThatThrownBy(() -> CalculadoraPrima.factorPorTramo(EDAD, 17))
            .isInstanceOf(IllegalStateException.class);
    }
}
