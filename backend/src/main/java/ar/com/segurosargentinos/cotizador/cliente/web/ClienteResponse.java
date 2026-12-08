package ar.com.segurosargentinos.cotizador.cliente.web;

import java.time.LocalDate;

/** Contrato de api.md 2 para GET /clientes. */
public record ClienteResponse(long id, String tipoDocumento, String numeroDocumento, String nombre,
                              String apellido, String razonSocial, LocalDate fechaNacimiento, Integer edad,
                              String email, String telefono, String domicilio, String codigoPostal,
                              String localidad, String provincia, String zona) {
}
