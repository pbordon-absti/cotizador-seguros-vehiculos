package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.cotizacion.service.CalculoService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** api.md: POST /api/cotizaciones/calcular (valida y calcula; no guarda). */
@RestController
@RequestMapping("/api/cotizaciones")
public class CotizacionController {

    private final CalculoService calculo;

    public CotizacionController(CalculoService calculo) {
        this.calculo = calculo;
    }

    @PostMapping("/calcular")
    public CalculoResponse calcular(@RequestBody CalculoRequest pedido) {
        return CalculoResponse.de(calculo.calcular(pedido.aPedido()));
    }
}
