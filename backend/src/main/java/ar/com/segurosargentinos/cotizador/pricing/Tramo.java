package ar.com.segurosargentinos.cotizador.pricing;

import java.math.BigDecimal;

/** Tramo de una tabla de factores (antiguedad o edad): desde <= valor <= hasta; hasta nulo = sin tope. */
public record Tramo(int desde, Integer hasta, BigDecimal factor) {

    public boolean contiene(int valor) {
        return valor >= desde && (hasta == null || valor <= hasta);
    }
}
