package ar.com.segurosargentinos.cotizador.cotizacion.domain;

import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanTarifa;
import ar.com.segurosargentinos.cotizador.pricing.Prima;
import ar.com.segurosargentinos.cotizador.pricing.Valuacion;
import java.math.BigDecimal;
import java.util.List;

/** Resultado de comparar (P6): la prima de cada plan, en orden RC, TERCEROS_COMPLETO, TODO_RIESGO. */
public record ResultadoComparacion(BigDecimal sumaAsegurada, Valuacion valuacion, List<PlanPrima> planes) {

    public record PlanPrima(PlanTarifa plan, Prima prima) {
    }
}
