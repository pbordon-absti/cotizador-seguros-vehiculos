package ar.com.segurosargentinos.cotizador.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Funcion pura de valuacion (S2 a S4): sin Spring, sin base, sin reloj. */
public final class Valuador {

    private Valuador() {
    }

    public static Valuacion valuar(BigDecimal valor0km, int antiguedad, BigDecimal depreciacionAnual,
                                   BigDecimal pisoValuacion, BigDecimal sumaMinPct, BigDecimal sumaMaxPct) {
        // S2: sugerida = max(v0 * (1 - dep * antiguedad), v0 * piso)
        BigDecimal factor = BigDecimal.ONE.subtract(depreciacionAnual.multiply(BigDecimal.valueOf(antiguedad)));
        BigDecimal depreciada = valor0km.multiply(factor);
        BigDecimal piso = valor0km.multiply(pisoValuacion);
        BigDecimal sugerida = depreciada.max(piso);
        // S3: minima y maxima sobre la sugerida; S4: solo 2 decimales, al final, sin redondeo a miles
        return new Valuacion(valor0km, antiguedad, dos(sugerida), dos(sugerida.multiply(sumaMinPct)),
            dos(sugerida.multiply(sumaMaxPct)));
    }

    private static BigDecimal dos(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
