package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.cliente.web.ClienteResponse;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.CotizacionDetalle;
import ar.com.segurosargentinos.cotizador.pricing.LineaDesglose;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Respuesta de guardar, 201 (api.md 2): lo de calcular mas id, numero, estado, creadaEn (con offset) y venceEl. */
public record CotizacionGuardadaResponse(long id, String numero, String estado, String creadaEn,
                                         LocalDate venceEl, ClienteResponse cliente,
                                         CalculoResponse.Vehiculo vehiculo, CalculoResponse.Plan plan,
                                         CalculoResponse.Suma suma, List<LineaDesglose> desglose,
                                         BigDecimal primaMensual, BigDecimal porcentajeImpuesto,
                                         BigDecimal impuestos, BigDecimal totalMensual) {

    public static CotizacionGuardadaResponse de(CotizacionDetalle d) {
        CalculoResponse c = CalculoResponse.de(d.resultado());
        return new CotizacionGuardadaResponse(d.id(), d.numero(), d.estado(),
            d.creadaEn().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), d.venceEl(), c.cliente(), c.vehiculo(),
            c.plan(), c.suma(), c.desglose(), c.primaMensual(), c.porcentajeImpuesto(), c.impuestos(),
            c.totalMensual());
    }
}
