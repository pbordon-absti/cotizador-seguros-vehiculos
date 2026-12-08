package ar.com.segurosargentinos.cotizador.poliza.domain;

import java.time.LocalDate;

/** Estado y vencimiento de una cotizacion leida con SELECT ... FOR UPDATE (backend.md 8, paso 1). */
public record CotizacionBloqueada(String estado, LocalDate venceEl) {
}
