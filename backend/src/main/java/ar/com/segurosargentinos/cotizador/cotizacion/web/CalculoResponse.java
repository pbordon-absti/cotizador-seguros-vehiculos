package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.cliente.web.ClienteResponse;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResultadoCalculo;
import ar.com.segurosargentinos.cotizador.pricing.CalculadoraPrima;
import ar.com.segurosargentinos.cotizador.pricing.LineaDesglose;
import java.math.BigDecimal;
import java.util.List;

/** Respuesta de calcular (api.md 2). Importes con 2 decimales; factores y tasa tal como estan en las tablas. */
public record CalculoResponse(ClienteResponse cliente, Vehiculo vehiculo, Plan plan, Suma suma,
                              List<LineaDesglose> desglose, BigDecimal primaMensual,
                              BigDecimal porcentajeImpuesto, BigDecimal impuestos, BigDecimal totalMensual) {

    public record Vehiculo(String tipo, String marca, String modelo, String version, int anioFabricacion,
                           int antiguedad, String patente, String tipoUso) {
    }

    public record Plan(String codigo, String nombre, BigDecimal tasaMensual) {
    }

    public record Suma(BigDecimal asegurada, BigDecimal sugerida, BigDecimal minima, BigDecimal maxima) {
    }

    public static CalculoResponse de(ResultadoCalculo r) {
        var v = r.version();
        var val = r.valuacion();
        return new CalculoResponse(ClienteResponse.de(r.cliente()),
            new Vehiculo(v.tipoVehiculo(), v.marca(), v.modelo(), v.version(), r.anioFabricacion(),
                val.antiguedad(), r.patente(), r.tipoUso()),
            new Plan(r.plan().codigo(), r.plan().nombre(), r.plan().tasaMensual()),
            new Suma(CalculadoraPrima.round2(r.sumaAsegurada()), val.sugerida(), val.minima(), val.maxima()),
            r.prima().desglose(), r.prima().primaMensual(), r.porcentajeImpuesto(), r.prima().impuestos(),
            r.prima().totalMensual());
    }
}
