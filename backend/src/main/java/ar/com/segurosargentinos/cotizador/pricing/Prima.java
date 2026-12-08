package ar.com.segurosargentinos.cotizador.pricing;

import java.math.BigDecimal;
import java.util.List;

/** Resultado del calculo de prima (Manual 7.1): desglose y los tres importes oficiales redondeados. */
public record Prima(List<LineaDesglose> desglose, BigDecimal primaMensual, BigDecimal impuestos,
                    BigDecimal totalMensual) {
}
