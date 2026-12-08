package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.cotizacion.service.CalculoService;
import ar.com.segurosargentinos.cotizador.cotizacion.service.CotizacionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * api.md: calcular (no guarda), guardar, listar (paginado) y detalle. No hay rutas que modifiquen o borren una
 * cotizacion (Q4). El productor sale siempre del token (Q5, Q6), nunca del pedido.
 */
@RestController
@RequestMapping("/api/cotizaciones")
public class CotizacionController {

    private final CalculoService calculo;
    private final CotizacionService cotizaciones;

    public CotizacionController(CalculoService calculo, CotizacionService cotizaciones) {
        this.calculo = calculo;
        this.cotizaciones = cotizaciones;
    }

    @PostMapping("/calcular")
    public CalculoResponse calcular(@RequestBody CalculoRequest pedido) {
        return CalculoResponse.de(calculo.calcular(pedido.aPedido()));
    }

    /** P6: compara los tres planes; no guarda nada. */
    @PostMapping("/comparar")
    public ComparacionResponse comparar(@RequestBody CalculoRequest pedido) {
        return ComparacionResponse.de(calculo.comparar(pedido.aPedido()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CotizacionGuardadaResponse guardar(@AuthenticationPrincipal Jwt jwt, @RequestBody CalculoRequest pedido) {
        return CotizacionGuardadaResponse.de(cotizaciones.guardar(productor(jwt), pedido.aPedido()));
    }

    @GetMapping
    public ListadoCotizacionesResponse listar(@AuthenticationPrincipal Jwt jwt,
                                              @RequestParam(required = false) String page,
                                              @RequestParam(required = false) String size) {
        return ListadoCotizacionesResponse.de(cotizaciones.listar(productor(jwt), page, size));
    }

    @GetMapping("/{id}")
    public CotizacionResponse detalle(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        long idNumerico;
        try {
            idNumerico = Long.parseLong(id.trim());
        } catch (NumberFormatException e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "COTIZACION_NO_ENCONTRADA", "Cotización no encontrada",
                null);
        }
        return CotizacionResponse.de(cotizaciones.detalle(idNumerico, productor(jwt)));
    }

    /** El subject del JWT es el id del productor (auth). */
    private static long productor(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
