package ar.com.segurosargentinos.cotizador.cliente.domain;

/** Cliente con su edad en anios cumplidos (nula para empresas, Manual 7.6). Vive en domain para que lo usen todas las capas. */
public record ClienteConEdad(Cliente cliente, Integer edad) {
}
