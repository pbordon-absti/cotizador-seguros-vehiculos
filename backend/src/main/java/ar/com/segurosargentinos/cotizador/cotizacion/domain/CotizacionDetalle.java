package ar.com.segurosargentinos.cotizador.cotizacion.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Cotizacion guardada (Q2: con los valores usados en su calculo, no con las tarifas de hoy). Es inmutable: solo
 * cambia el estado (Q4). {@code polizaId} y {@code polizaNumero} son nulos mientras no se emite (se leen de poliza).
 */
public record CotizacionDetalle(long id, String numero, String estado, OffsetDateTime creadaEn, LocalDate venceEl,
                                ResultadoCalculo resultado, Long polizaId, String polizaNumero) {

    public CotizacionDetalle conEstado(String nuevoEstado) {
        return new CotizacionDetalle(id, numero, nuevoEstado, creadaEn, venceEl, resultado, polizaId, polizaNumero);
    }
}
