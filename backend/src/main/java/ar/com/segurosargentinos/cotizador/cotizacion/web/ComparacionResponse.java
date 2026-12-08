package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResultadoComparacion;
import ar.com.segurosargentinos.cotizador.pricing.CalculadoraPrima;
import java.math.BigDecimal;
import java.util.List;

/** Respuesta de comparar (api.md 2): suma y los tres planes con sus importes a 2 decimales. */
public record ComparacionResponse(CalculoResponse.Suma suma, List<PlanPrecio> planes) {

    public record PlanRef(String codigo, String nombre) {
    }

    public record PlanPrecio(PlanRef plan, BigDecimal primaMensual, BigDecimal impuestos,
                             BigDecimal totalMensual) {
    }

    public static ComparacionResponse de(ResultadoComparacion r) {
        var val = r.valuacion();
        return new ComparacionResponse(
            new CalculoResponse.Suma(CalculadoraPrima.round2(r.sumaAsegurada()), val.sugerida(), val.minima(),
                val.maxima()),
            r.planes().stream().map(p -> new PlanPrecio(new PlanRef(p.plan().codigo(), p.plan().nombre()),
                p.prima().primaMensual(), p.prima().impuestos(), p.prima().totalMensual())).toList());
    }
}
