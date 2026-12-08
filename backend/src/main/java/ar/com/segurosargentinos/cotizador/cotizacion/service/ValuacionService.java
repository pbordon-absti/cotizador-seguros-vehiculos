package ar.com.segurosargentinos.cotizador.cotizacion.service;

import ar.com.segurosargentinos.cotizador.catalogo.domain.VersionValuable;
import ar.com.segurosargentinos.cotizador.catalogo.service.CatalogoService;
import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.common.ParametroRepository;
import ar.com.segurosargentinos.cotizador.pricing.Valuacion;
import ar.com.segurosargentinos.cotizador.pricing.Valuador;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** HU-04: valuacion sugerida, minima y maxima (S1 a S6). */
@Service
public class ValuacionService {

    private final CatalogoService catalogo;
    private final ParametroRepository parametros;
    private final Clock clock;

    public ValuacionService(CatalogoService catalogo, ParametroRepository parametros, Clock clock) {
        this.catalogo = catalogo;
        this.parametros = parametros;
        this.clock = clock;
    }

    public Valuacion valuar(String versionIdTxt, String anioTxt) {
        long versionId = numero(versionIdTxt, "versionId");
        int anioMinimo = parametros.getInt("ANIO_MINIMO");
        int actual = LocalDate.now(clock).getYear();
        int anio = (int) numero(anioTxt, "anio");
        if (anio < anioMinimo || anio > actual) {
            throw invalido("anio debe estar entre " + anioMinimo + " y " + actual, "anio");
        }
        VersionValuable version = catalogo.versionValuable(versionId).orElseThrow(() ->
            new ApiException(HttpStatus.NOT_FOUND, "VERSION_NO_ENCONTRADA", "Versión no encontrada", null));
        // V4: el modelo debe existir ese anio
        if (version.disponibleDesde() > anio) {
            throw invalido("El modelo no estaba disponible en ese año", "anio");
        }
        // S6
        if (version.valor0km() == null) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "SIN_VALUACION",
                "No hay valuación disponible para este vehículo", null);
        }
        return valuar(version.valor0km(), actual - anio);
    }

    /** S2 a S4 con los parametros de negocio de la tabla parametro (sirve tambien a calcular y guardar). */
    public Valuacion valuar(java.math.BigDecimal valor0km, int antiguedad) {
        return Valuador.valuar(valor0km, antiguedad,
            parametros.getDecimal("DEPRECIACION_ANUAL"), parametros.getDecimal("PISO_VALUACION"),
            parametros.getDecimal("SUMA_MIN_PCT"), parametros.getDecimal("SUMA_MAX_PCT"));
    }

    private long numero(String valor, String campo) {
        try {
            return Long.parseLong(valor == null ? "" : valor.trim());
        } catch (NumberFormatException e) {
            throw invalido(campo + " debe ser numérico", campo);
        }
    }

    private ApiException invalido(String mensaje, String campo) {
        return new ApiException(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", mensaje, campo);
    }
}
