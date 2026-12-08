package ar.com.segurosargentinos.cotizador.cliente.web;

import java.time.LocalDate;

/** Contrato de api.md 2 para GET /clientes. */
public record ClienteResponse(long id, String tipoDocumento, String numeroDocumento, String nombre,
                              String apellido, String razonSocial, LocalDate fechaNacimiento, Integer edad,
                              String email, String telefono, String domicilio, String codigoPostal,
                              String localidad, String provincia, String zona) {

    public static ClienteResponse de(ar.com.segurosargentinos.cotizador.cliente.service.ClienteService.ClienteConEdad r) {
        var c = r.cliente();
        return new ClienteResponse(c.id(), c.tipoDocumento(), c.numeroDocumento(), c.nombre(), c.apellido(),
            c.razonSocial(), c.fechaNacimiento(), r.edad(), c.email(), c.telefono(), c.domicilio(),
            c.codigoPostal(), c.ubicacion().localidad(), c.ubicacion().provincia(), c.ubicacion().zonaCodigo());
    }
}
