package ar.com.segurosargentinos.cotizador.catalogo.domain;

import java.util.List;

/** Plan de cobertura (sin tasa), con las 7 coberturas y si el plan las incluye (P5, D-26). */
public record PlanCobertura(String codigo, String nombre, String descripcion, List<CoberturaPlan> coberturas) {

    public record CoberturaPlan(String codigo, String nombre, String descripcion, boolean incluida) {
    }
}
