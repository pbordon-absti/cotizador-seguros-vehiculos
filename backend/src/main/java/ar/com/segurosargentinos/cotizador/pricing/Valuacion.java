package ar.com.segurosargentinos.cotizador.pricing;

import java.math.BigDecimal;

/** Resultado de la valuacion (S2 a S4). Importes con 2 decimales. */
public record Valuacion(BigDecimal valor0km, int antiguedad, BigDecimal sugerida, BigDecimal minima,
                        BigDecimal maxima) {
}
