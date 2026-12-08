package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.cotizacion.service.ValuacionService;
import ar.com.segurosargentinos.cotizador.pricing.Valuacion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** api.md: GET /api/valuacion. Parametros opcionales aca: el servicio devuelve PARAMETRO_INVALIDO. */
@RestController
@RequestMapping("/api/valuacion")
public class ValuacionController {

    private final ValuacionService service;

    public ValuacionController(ValuacionService service) {
        this.service = service;
    }

    @GetMapping
    public Valuacion valuar(@RequestParam(required = false) String versionId,
                            @RequestParam(required = false) String anio) {
        return service.valuar(versionId, anio);
    }
}
