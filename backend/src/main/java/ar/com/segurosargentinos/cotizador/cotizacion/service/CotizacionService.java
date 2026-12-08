package ar.com.segurosargentinos.cotizador.cotizacion.service;

import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.common.ParametroRepository;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.CotizacionDetalle;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.PaginaCotizaciones;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.PedidoCotizacion;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResultadoCalculo;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResumenCotizacion;
import ar.com.segurosargentinos.cotizador.cotizacion.repository.CotizacionRepository;
import ar.com.segurosargentinos.cotizador.numeracion.service.NumeracionService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * HU-06 a HU-09: guardar, consultar y listar cotizaciones. El vencimiento se resuelve al leer (backend.md 5,
 * D-15). Cada productor ve solo lo suyo (Q5). Nunca se registran datos del pedido en logs.
 */
@Service
public class CotizacionService {

    private static final String CALCULATED = "CALCULATED";
    private static final String EXPIRED = "EXPIRED";

    private final CalculoService calculo;
    private final NumeracionService numeracion;
    private final CotizacionRepository repo;
    private final ParametroRepository parametros;
    private final Clock clock;

    public CotizacionService(CalculoService calculo, NumeracionService numeracion, CotizacionRepository repo,
                             ParametroRepository parametros, Clock clock) {
        this.calculo = calculo;
        this.numeracion = numeracion;
        this.repo = repo;
        this.parametros = parametros;
        this.clock = clock;
    }

    /**
     * Backend.md 7: en una transaccion, valida y recalcula con las tarifas actuales (mismo orden que calcular;
     * ningun importe del cliente se usa), toma el numero COT, inserta con todos los valores usados (Q2) en estado
     * CALCULATED y con el productor del token (Q6). Si algo falla se revierte todo, incluido el numero.
     */
    @Transactional
    public CotizacionDetalle guardar(long productorId, PedidoCotizacion pedido) {
        ResultadoCalculo resultado = calculo.calcular(pedido);
        String numero = numeracion.siguienteCotizacion();
        OffsetDateTime creadaEn = OffsetDateTime.ofInstant(clock.instant().truncatedTo(ChronoUnit.SECONDS),
            clock.getZone());
        // Q3, Relev. #36: vence_el = fecha de creacion (Buenos Aires) + VIGENCIA_COTIZACION_DIAS
        LocalDate venceEl = creadaEn.toLocalDate().plusDays(parametros.getInt("VIGENCIA_COTIZACION_DIAS"));
        long id = repo.insertar(numero, productorId, resultado, CALCULATED, creadaEn, venceEl);
        return new CotizacionDetalle(id, numero, CALCULATED, creadaEn, venceEl, resultado, null, null);
    }

    /** Q5: ajena o inexistente = 404. Aplica el vencimiento y lo persiste (backend.md 5a). */
    @Transactional
    public CotizacionDetalle detalle(long id, long productorId) {
        CotizacionDetalle d = repo.buscar(id, productorId).orElseThrow(CotizacionService::noEncontrada);
        if (CALCULATED.equals(d.estado()) && LocalDate.now(clock).isAfter(d.venceEl())) { // E3, Q3
            if (repo.marcarVencida(id) == 0) {
                // cambio de estado concurrente (p. ej. se emitio justo ahora): se vuelve a leer
                return repo.buscar(id, productorId).orElseThrow(CotizacionService::noEncontrada);
            }
            return d.conEstado(EXPIRED);
        }
        return d;
    }

    /**
     * Listado paginado (D-23, Relev. #37). Los parametros se validan antes de tocar nada; luego se vencen todas las
     * cotizaciones vencidas del productor (no solo las de la pagina) en la misma transaccion.
     */
    @Transactional
    public PaginaCotizaciones listar(long productorId, String pageTexto, String sizeTexto) {
        int tamanioMax = parametros.getInt("PAGINA_TAMANIO_MAX");
        int size = sizeTexto == null ? parametros.getInt("PAGINA_TAMANIO_DEFECTO")
            : entero(sizeTexto, "size");
        if (size < 1 || size > tamanioMax) {
            throw invalido("size debe estar entre 1 y " + tamanioMax, "size");
        }
        long page = pageTexto == null ? 0 : largo(pageTexto, "page");
        if (page < 0) {
            throw invalido("page no puede ser negativo", "page");
        }
        repo.marcarVencidasDelProductor(productorId, LocalDate.now(clock));
        long total = repo.contar(productorId);
        long totalPaginas = (total + size - 1) / size;
        List<ResumenCotizacion> contenido = page >= totalPaginas || page > Long.MAX_VALUE / size ? List.of()
            : repo.listar(productorId, size, page * size);
        return new PaginaCotizaciones(contenido, page, size, total, totalPaginas);
    }

    private static int entero(String valor, String campo) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw invalido(campo + " debe ser numérico", campo);
        }
    }

    private static long largo(String valor, String campo) {
        try {
            return Long.parseLong(valor.trim());
        } catch (NumberFormatException e) {
            throw invalido(campo + " debe ser numérico", campo);
        }
    }

    private static ApiException invalido(String mensaje, String campo) {
        return new ApiException(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", mensaje, campo);
    }

    private static ApiException noEncontrada() {
        return new ApiException(HttpStatus.NOT_FOUND, "COTIZACION_NO_ENCONTRADA", "Cotización no encontrada",
            null);
    }
}
