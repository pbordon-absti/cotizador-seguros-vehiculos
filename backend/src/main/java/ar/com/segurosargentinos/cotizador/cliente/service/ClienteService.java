package ar.com.segurosargentinos.cotizador.cliente.service;

import ar.com.segurosargentinos.cotizador.cliente.domain.Cliente;
import ar.com.segurosargentinos.cotizador.cliente.repository.ClienteRepository;
import ar.com.segurosargentinos.cotizador.common.ApiException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Manual C1 a C4, C7: busqueda de cliente por documento. No se registran documentos en logs. */
@Service
public class ClienteService {

    private static final String OBLIGATORIO = "Completá este campo";
    private static final String DOC_INVALIDO = "El número de documento no es válido";
    private static final int[] PESOS_CUIT = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};

    private final ClienteRepository clientes;
    private final Clock clock;

    public ClienteService(ClienteRepository clientes, Clock clock) {
        this.clientes = clientes;
        this.clock = clock;
    }

    public record ClienteConEdad(Cliente cliente, Integer edad) {
    }

    public ClienteConEdad buscar(String tipoDocumento, String numero) {
        if (tipoDocumento == null || tipoDocumento.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAMPO_OBLIGATORIO", OBLIGATORIO, "tipoDocumento");
        }
        if (numero == null || numero.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAMPO_OBLIGATORIO", OBLIGATORIO, "numero");
        }
        String tipo = tipoDocumento.trim();
        if (!tipo.equals("DNI") && !tipo.equals("CUIT")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO",
                "tipoDocumento debe ser DNI o CUIT", "tipoDocumento");
        }
        String normalizado = tipo.equals("DNI") ? normalizarDni(numero.trim()) : normalizarCuit(numero.trim());
        Cliente c = clientes.findByDocumento(tipo, normalizado).orElseThrow(() ->
            new ApiException(HttpStatus.NOT_FOUND, "CLIENTE_NO_ENCONTRADO", "Cliente no encontrado", null));
        Integer edad = c.fechaNacimiento() == null ? null
            : Period.between(c.fechaNacimiento(), LocalDate.now(clock)).getYears();
        return new ClienteConEdad(c, edad);
    }

    /** C3: 7 u 8 digitos numericos. */
    private String normalizarDni(String n) {
        if (!n.matches("[0-9]{7,8}")) {
            throw invalido();
        }
        return n;
    }

    /** C4 / D-13: 11 digitos con o sin guiones, digito verificador estandar. */
    private String normalizarCuit(String n) {
        String d = n.replace("-", "");
        if (!d.matches("[0-9]{11}")) {
            throw invalido();
        }
        int suma = 0;
        for (int i = 0; i < 10; i++) {
            suma += (d.charAt(i) - '0') * PESOS_CUIT[i];
        }
        int dv = 11 - (suma % 11);
        if (dv == 11) {
            dv = 0;
        }
        if (dv == 10 || dv != d.charAt(10) - '0') {
            throw invalido();
        }
        return d;
    }

    private ApiException invalido() {
        return new ApiException(HttpStatus.BAD_REQUEST, "DOCUMENTO_INVALIDO", DOC_INVALIDO, "numero");
    }
}
