package ar.com.segurosargentinos.cotizador.catalogo.domain;

import java.math.BigDecimal;

/** Version con su tipo de vehiculo, marca y modelo (para validar y mostrar en la cotizacion). */
public record VersionDetalle(long id, String tipoVehiculo, String marca, String modelo, String version,
                             BigDecimal valor0km, int disponibleDesde) {
}
