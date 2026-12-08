package ar.com.segurosargentinos.cotizador.cliente.web;

import ar.com.segurosargentinos.cotizador.cliente.domain.Cliente;
import ar.com.segurosargentinos.cotizador.cliente.service.ClienteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    /** GET /api/clientes (api.md 1). Parametros opcionales aca: el servicio devuelve CAMPO_OBLIGATORIO. */
    @GetMapping
    public ClienteResponse buscar(@RequestParam(required = false) String tipoDocumento,
                                  @RequestParam(required = false) String numero) {
        ClienteService.ClienteConEdad r = service.buscar(tipoDocumento, numero);
        Cliente c = r.cliente();
        return new ClienteResponse(c.id(), c.tipoDocumento(), c.numeroDocumento(), c.nombre(), c.apellido(),
            c.razonSocial(), c.fechaNacimiento(), r.edad(), c.email(), c.telefono(), c.domicilio(),
            c.codigoPostal(), c.ubicacion().localidad(), c.ubicacion().provincia(), c.ubicacion().zonaCodigo());
    }
}
