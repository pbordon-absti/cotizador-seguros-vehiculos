package ar.com.segurosargentinos.cotizador.cotizacion.domain;

import java.math.BigDecimal;

/** Pedido de calcular/guardar (api.md 2). Unico importe del cliente: sumaAsegurada (D-04). */
public record PedidoCotizacion(String tipoDocumento, String numeroDocumento, String tipoVehiculo,
                               Integer anioFabricacion, Long versionId, String tipoUso, String patente,
                               String plan, BigDecimal sumaAsegurada) {
}
