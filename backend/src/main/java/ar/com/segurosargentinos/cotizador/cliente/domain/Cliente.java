package ar.com.segurosargentinos.cotizador.cliente.domain;

import java.time.LocalDate;

/** Cliente (solo lectura, C6). Persona (DNI) o empresa (CUIT). */
public record Cliente(long id, String tipoDocumento, String numeroDocumento, String nombre, String apellido,
                      String razonSocial, LocalDate fechaNacimiento, String email, String telefono,
                      String domicilio, String codigoPostal, Ubicacion ubicacion) {
}
