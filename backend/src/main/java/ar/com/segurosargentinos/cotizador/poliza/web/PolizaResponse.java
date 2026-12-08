package ar.com.segurosargentinos.cotizador.poliza.web;

import ar.com.segurosargentinos.cotizador.cliente.web.ClienteResponse;
import ar.com.segurosargentinos.cotizador.cotizacion.web.CalculoResponse;
import ar.com.segurosargentinos.cotizador.poliza.domain.PolizaVista;
import ar.com.segurosargentinos.cotizador.pricing.LineaDesglose;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Respuesta de emitir y de consultar poliza (api.md 2). Los datos salen de la cotizacion de origen (E6). */
public record PolizaResponse(long id, String numero, String estado, LocalDate fechaInicio, LocalDate fechaFin,
                             CotizacionRef cotizacion, ClienteResponse cliente, CalculoResponse.Vehiculo vehiculo,
                             CalculoResponse.Plan plan, CalculoResponse.Suma suma, List<LineaDesglose> desglose,
                             BigDecimal primaMensual, BigDecimal porcentajeImpuesto, BigDecimal impuestos,
                             BigDecimal totalMensual) {

    public record CotizacionRef(long id, String numero) {
    }

    public static PolizaResponse de(PolizaVista p) {
        CalculoResponse c = CalculoResponse.de(p.cotizacion().resultado());
        return new PolizaResponse(p.id(), p.numero(), p.estado(), p.fechaInicio(), p.fechaFin(),
            new CotizacionRef(p.cotizacion().id(), p.cotizacion().numero()), c.cliente(), c.vehiculo(), c.plan(),
            c.suma(), c.desglose(), c.primaMensual(), c.porcentajeImpuesto(), c.impuestos(), c.totalMensual());
    }
}
