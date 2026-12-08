package ar.com.segurosargentinos.cotizador.testsupport;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ruta protegida SOLO de pruebas (vive en src/test, no se empaqueta).
 * GET /api/cotizaciones todavia no existe (etapa 8); CA-AUT-05 necesita un 200 detras del filtro Bearer,
 * asi que se prueba contra esta ruta.
 */
@RestController
public class ProtectedProbeController {

    @GetMapping("/api/test/protegida")
    public String protegida() {
        return "ok";
    }
}
