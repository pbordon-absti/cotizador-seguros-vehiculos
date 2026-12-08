package ar.com.segurosargentinos.cotizador.pricing;

import java.math.BigDecimal;

/** Una linea del desglose: concepto, factor aplicado (nulo en la base) e importe acumulado con 2 decimales. */
public record LineaDesglose(String concepto, BigDecimal factor, BigDecimal importe) {
}
