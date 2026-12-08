package ar.com.segurosargentinos.cotizador.poliza.domain;

import ar.com.segurosargentinos.cotizador.cotizacion.domain.CotizacionDetalle;
import java.time.LocalDate;

/**
 * Poliza emitida (E6): solo guarda numero, estado y vigencia; los datos comerciales se leen de la cotizacion
 * de origen, que es inmutable.
 */
public record PolizaVista(long id, String numero, String estado, LocalDate fechaInicio, LocalDate fechaFin,
                          CotizacionDetalle cotizacion) {
}
