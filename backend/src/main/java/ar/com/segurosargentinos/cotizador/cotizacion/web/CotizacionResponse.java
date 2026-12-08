package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.cliente.web.ClienteResponse;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.CotizacionDetalle;
import ar.com.segurosargentinos.cotizador.pricing.LineaDesglose;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Detalle de una cotizacion (api.md 2): lo de calcular mas id, numero, estado, creadaEn, venceEl y
 * {@code poliza {id, numero} | null}. No expone productor ni ids internos de catalogo.
 */
public record CotizacionResponse(long id, String numero, String estado, String creadaEn, LocalDate venceEl,
                                 ClienteResponse cliente, CalculoResponse.Vehiculo vehiculo,
                                 CalculoResponse.Plan plan, CalculoResponse.Suma suma,
                                 List<LineaDesglose> desglose, BigDecimal primaMensual,
                                 BigDecimal porcentajeImpuesto, BigDecimal impuestos, BigDecimal totalMensual,
                                 PolizaRef poliza) {

    public record PolizaRef(long id, String numero) {
    }

    public static CotizacionResponse de(CotizacionDetalle d) {
        CalculoResponse c = CalculoResponse.de(d.resultado());
        PolizaRef poliza = d.polizaId() == null ? null : new PolizaRef(d.polizaId(), d.polizaNumero());
        return new CotizacionResponse(d.id(), d.numero(), d.estado(),
            d.creadaEn().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), d.venceEl(), c.cliente(), c.vehiculo(),
            c.plan(), c.suma(), c.desglose(), c.primaMensual(), c.porcentajeImpuesto(), c.impuestos(),
            c.totalMensual(), poliza);
    }
}
