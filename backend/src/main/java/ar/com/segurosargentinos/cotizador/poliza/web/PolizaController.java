package ar.com.segurosargentinos.cotizador.poliza.web;

import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.poliza.service.PolizaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** api.md: emitir poliza (E7: un solo POST, sin aprobacion) y consultarla. El productor sale del token (E10). */
@RestController
public class PolizaController {

    private final PolizaService polizas;

    public PolizaController(PolizaService polizas) {
        this.polizas = polizas;
    }

    @PostMapping("/api/cotizaciones/{id}/poliza")
    @ResponseStatus(HttpStatus.CREATED)
    public PolizaResponse emitir(@AuthenticationPrincipal Jwt jwt, @PathVariable String id,
                                 @RequestBody(required = false) EmitirRequest pedido) {
        long cotizacionId;
        try {
            cotizacionId = Long.parseLong(id.trim());
        } catch (NumberFormatException e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "COTIZACION_NO_ENCONTRADA", "Cotización no encontrada",
                null);
        }
        String fecha = pedido == null ? null : pedido.fechaInicio();
        return PolizaResponse.de(polizas.emitir(cotizacionId, productor(jwt), fecha));
    }

    @GetMapping("/api/polizas/{id}")
    public PolizaResponse detalle(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        long polizaId;
        try {
            polizaId = Long.parseLong(id.trim());
        } catch (NumberFormatException e) {
            throw PolizaService.noEncontrada();
        }
        return PolizaResponse.de(polizas.detalle(polizaId, productor(jwt)));
    }

    private static long productor(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
