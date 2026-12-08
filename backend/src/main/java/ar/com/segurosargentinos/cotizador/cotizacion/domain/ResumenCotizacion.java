package ar.com.segurosargentinos.cotizador.cotizacion.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Fila del listado "Mis cotizaciones" (Manual 5.5). {@code cliente} es nombre y apellido, o razon social. */
public record ResumenCotizacion(long id, String numero, OffsetDateTime creadaEn, String cliente,
                                String tipoVehiculo, String marca, String modelo, String plan,
                                BigDecimal totalMensual, String estado) {
}
