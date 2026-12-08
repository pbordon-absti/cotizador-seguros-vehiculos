package ar.com.segurosargentinos.cotizador.catalogo.domain;

import java.math.BigDecimal;

/** Plan con su tasa mensual (P1, Manual 7.2). */
public record PlanTarifa(String codigo, String nombre, BigDecimal tasaMensual) {
}
