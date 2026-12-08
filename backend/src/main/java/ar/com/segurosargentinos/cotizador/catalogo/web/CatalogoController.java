package ar.com.segurosargentinos.cotizador.catalogo.web;

import ar.com.segurosargentinos.cotizador.catalogo.domain.Opcion;
import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanCobertura;
import ar.com.segurosargentinos.cotizador.catalogo.domain.Uso;
import ar.com.segurosargentinos.cotizador.catalogo.service.CatalogoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** api.md 2. Parametros opcionales aca: el servicio devuelve PARAMETRO_INVALIDO. */
@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping("/marcas")
    public List<Opcion> marcas(@RequestParam(required = false) String tipo,
                               @RequestParam(required = false) String anio) {
        return service.marcas(tipo, anio);
    }

    @GetMapping("/modelos")
    public List<Opcion> modelos(@RequestParam(required = false) String tipo,
                                @RequestParam(required = false) String anio,
                                @RequestParam(required = false) String marcaId) {
        return service.modelos(tipo, anio, marcaId);
    }

    @GetMapping("/versiones")
    public List<Opcion> versiones(@RequestParam(required = false) String modeloId) {
        return service.versiones(modeloId);
    }

    @GetMapping("/usos")
    public List<Uso> usos(@RequestParam(required = false) String tipo) {
        return service.usos(tipo);
    }

    @GetMapping("/planes")
    public List<PlanCobertura> planes() {
        return service.planes();
    }
}
