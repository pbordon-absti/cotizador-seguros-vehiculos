package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.cotizacion.service.CalculoService;
import ar.com.segurosargentinos.cotizador.cotizacion.service.CotizacionService;
import ar.com.segurosargentinos.cotizador.common.PdfRespuesta;
import ar.com.segurosargentinos.cotizador.documento.service.DocumentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    private final DocumentoService documentos;

    public CotizacionController(CalculoService calculo, CotizacionService cotizaciones,
                                DocumentoService documentos) {
        this.calculo = calculo;
        this.cotizaciones = cotizaciones;
        this.documentos = documentos;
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

    /** HU-22: PDF del detalle (mismas reglas de acceso que el detalle). */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        long idNumerico;
        try {
            idNumerico = Long.parseLong(id.trim());
        } catch (NumberFormatException e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "COTIZACION_NO_ENCONTRADA", "Cotización no encontrada",
                null);
        }
        return PdfRespuesta.de(documentos.pdfCotizacion(idNumerico, productor(jwt)));
    }

    /** El subject del JWT es el id del productor (auth). */
    private static long productor(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
