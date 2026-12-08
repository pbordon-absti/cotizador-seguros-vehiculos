package ar.com.segurosargentinos.cotizador.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Unitario puro de CA-VAL-01..06 (sin Spring). */
class ValuadorTest {

    static final BigDecimal DEP = new BigDecimal("0.05");
    static final BigDecimal PISO = new BigDecimal("0.30");
    static final BigDecimal MIN = new BigDecimal("0.80");
    static final BigDecimal MAX = new BigDecimal("1.20");

    Valuacion val(String v0, int antig) {
        return Valuador.valuar(new BigDecimal(v0), antig, DEP, PISO, MIN, MAX);
    }

    void assertImporte(String esperado, BigDecimal real) {
        assertEquals(new BigDecimal(esperado), real);
    }

    @Test
    void computesSuggestedMinMaxUnit_S3() {
        Valuacion v = val("18000000", 8);
        assertImporte("10800000.00", v.sugerida());
        assertImporte("8640000.00", v.minima());
        assertImporte("12960000.00", v.maxima());
        assertEquals(8, v.antiguedad());
    }

    @Test
    void suggestedSumAppliesFloorUnit_S2() {
        Valuacion v = val("22000000", 16);
        assertImporte("6600000.00", v.sugerida());
        assertImporte("5280000.00", v.minima());
        assertImporte("7920000.00", v.maxima());
    }

    @Test
    void floorNotAppliedYetUnit_S2() {
        assertImporte("7700000.00", val("22000000", 13).sugerida());
    }

    @Test
    void floorReachedAtAge14Unit_S2() {
        assertImporte("6600000.00", val("22000000", 14).sugerida());
    }

    @Test
    void currentYearHasNoDepreciationUnit_S2() {
        assertImporte("18000000.00", val("18000000", 0).sugerida());
    }

    @Test
    void keepsAmountsWithoutRoundingToThousandsUnit_S4() {
        Valuacion v = val("2070000", 1);
        assertImporte("1966500.00", v.sugerida());
        assertImporte("1573200.00", v.minima());
        assertImporte("2359800.00", v.maxima());
    }
}
