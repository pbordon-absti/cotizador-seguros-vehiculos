package ar.com.segurosargentinos.cotizador.poliza.web;

/** Cuerpo de la emision (api.md 2). La fecha llega como texto para validar el formato en el servicio. */
public record EmitirRequest(String fechaInicio) {
}
