package ar.com.segurosargentinos.cotizador.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Funciones puras de calculo de prima (backend.md 4.3): sin Spring, sin base, sin reloj. */
public final class CalculadoraPrima {

    private CalculadoraPrima() {
    }

    /** Unico redondeo del sistema: 2 decimales, HALF_UP (Manual 7.1). */
    public static BigDecimal round2(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    /** 4.1: factor del tramo que contiene el valor; sin tramo es un error interno. */
    public static BigDecimal factorPorTramo(List<Tramo> tramos, int valor) {
        return tramos.stream().filter(t -> t.contiene(valor)).findFirst()
            .orElseThrow(() -> new IllegalStateException("No hay tramo para el valor " + valor)).factor();
    }

    /** 4.3: el subtotal no se redondea en el medio; el desglose muestra acumulados con 2 decimales. */
    public static Prima calcular(BigDecimal suma, BigDecimal tasa, BigDecimal factorGeo, BigDecimal factorUso,
                                 BigDecimal factorAntiguedad, BigDecimal factorEdad, BigDecimal impuestoPct) {
        BigDecimal acumulado = suma.multiply(tasa);
        LineaDesglose base = new LineaDesglose("Base del plan", null, round2(acumulado));
        acumulado = acumulado.multiply(factorGeo);
        LineaDesglose geo = new LineaDesglose("Factor geográfico", factorGeo, round2(acumulado));
        acumulado = acumulado.multiply(factorUso);
        LineaDesglose uso = new LineaDesglose("Factor de uso", factorUso, round2(acumulado));
        acumulado = acumulado.multiply(factorAntiguedad);
        LineaDesglose antig = new LineaDesglose("Factor de antigüedad", factorAntiguedad, round2(acumulado));
        acumulado = acumulado.multiply(factorEdad);
        LineaDesglose edad = new LineaDesglose("Factor de edad", factorEdad, round2(acumulado));
        BigDecimal prima = round2(acumulado);
        BigDecimal impuestos = round2(prima.multiply(impuestoPct));
        return new Prima(List.of(base, geo, uso, antig, edad), prima, impuestos, prima.add(impuestos));
    }
}
