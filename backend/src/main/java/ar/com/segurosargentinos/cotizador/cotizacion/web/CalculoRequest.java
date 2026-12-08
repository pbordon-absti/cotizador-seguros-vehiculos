package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.cotizacion.domain.PedidoCotizacion;
import java.math.BigDecimal;

/** Cuerpo de calcular y guardar (api.md 2). Los campos desconocidos del JSON se ignoran (P3). */
public record CalculoRequest(String tipoDocumento, String numeroDocumento, String tipoVehiculo,
                             Integer anioFabricacion, Long versionId, String tipoUso, String patente,
                             String plan, BigDecimal sumaAsegurada) {

    public PedidoCotizacion aPedido() {
        return new PedidoCotizacion(tipoDocumento, numeroDocumento, tipoVehiculo, anioFabricacion, versionId,
            tipoUso, patente, plan, sumaAsegurada);
    }
}
