package ar.com.segurosargentinos.cotizador.poliza.domain;

import java.time.LocalDate;

/** Fila de la tabla poliza (sin datos de la cotizacion). */
public record FilaPoliza(long id, String numero, String estado, LocalDate fechaInicio, LocalDate fechaFin,
                         long cotizacionId) {
}
