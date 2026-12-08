package ar.com.segurosargentinos.cotizador.catalogo.domain;

import java.math.BigDecimal;

/** Datos de una version necesarios para valuar: valor 0km (puede ser nulo) y anio desde el que existe el modelo. */
public record VersionValuable(BigDecimal valor0km, int disponibleDesde) {
}
