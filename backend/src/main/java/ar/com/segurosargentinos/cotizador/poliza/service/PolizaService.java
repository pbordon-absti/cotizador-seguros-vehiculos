package ar.com.segurosargentinos.cotizador.poliza.service;

import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.common.ParametroRepository;
import ar.com.segurosargentinos.cotizador.cotizacion.service.CotizacionService;
import ar.com.segurosargentinos.cotizador.numeracion.service.NumeracionService;
import ar.com.segurosargentinos.cotizador.poliza.domain.CotizacionBloqueada;
import ar.com.segurosargentinos.cotizador.poliza.domain.FilaPoliza;
import ar.com.segurosargentinos.cotizador.poliza.domain.PolizaVista;
import ar.com.segurosargentinos.cotizador.poliza.repository.PolizaRepository;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * HU-09 y HU-10: emision (backend.md 8) y consulta de polizas. "Hoy" sale del Clock (D-02). Nunca se registran
 * datos del pedido en logs.
 */
@Service
public class PolizaService {

    private final PolizaRepository repo;
    private final CotizacionService cotizaciones;
    private final NumeracionService numeracion;
    private final ParametroRepository parametros;
    private final Clock clock;

    public PolizaService(PolizaRepository repo, CotizacionService cotizaciones, NumeracionService numeracion,
                         ParametroRepository parametros, Clock clock) {
        this.repo = repo;
        this.cotizaciones = cotizaciones;
        this.numeracion = numeracion;
        this.parametros = parametros;
        this.clock = clock;
    }

    /**
     * Un unico metodo transaccional. {@code noRollbackFor}: todos los ApiException se lanzan antes de cualquier
     * escritura salvo el pase a EXPIRED de la cotizacion, que debe conservarse aunque el pedido falle (CA-EMI-14).
     * Tras el primer insert no se lanza ningun ApiException; cualquier otra excepcion si revierte todo.
     */
    @Transactional(noRollbackFor = ApiException.class)
    public PolizaVista emitir(long cotizacionId, long productorId, String fechaInicioTexto) {
        // Paso 1 (Q5, E10): por id y productor, con bloqueo (E2)
        CotizacionBloqueada c = repo.bloquearCotizacion(cotizacionId, productorId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COTIZACION_NO_ENCONTRADA",
                "Cotización no encontrada", null));
        LocalDate hoy = LocalDate.now(clock);
        String estado = c.estado();
        // Paso 2 (E3): vencimiento persistido antes de evaluar E1/E3
        if ("CALCULATED".equals(estado) && hoy.isAfter(c.venceEl())) {
            repo.marcarCotizacionVencida(cotizacionId);
            estado = "EXPIRED";
        }
        // Paso 3 (E1, E2)
        if ("EMITTED".equals(estado)) {
            String existente = repo.numeroDePolizaDeCotizacion(cotizacionId).orElse("");
            throw new ApiException(HttpStatus.CONFLICT, "COTIZACION_YA_EMITIDA",
                "Esta cotización ya fue emitida (póliza " + existente + ")", null);
        }
        // Paso 4 (E3, E1)
        if (!"CALCULATED".equals(estado)) {
            throw new ApiException(HttpStatus.CONFLICT, "COTIZACION_VENCIDA",
                "La cotización está vencida. Generá una nueva", null);
        }
        // Paso 5 (E4)
        LocalDate inicio = fechaInicio(fechaInicioTexto);
        int dias = parametros.getInt("INICIO_MAX_DIAS");
        if (inicio.isBefore(hoy) || inicio.isAfter(hoy.plusDays(dias))) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "FECHA_INICIO_INVALIDA",
                "La fecha de inicio debe estar entre hoy y los próximos 30 días", "fechaInicio");
        }
        // Paso 6 (E5, E8, E9): 29/02 + 1 anio cae en 28/02
        String numero = numeracion.siguientePoliza();
        LocalDate fin = inicio.plusYears(1);
        OffsetDateTime emitidaEn = OffsetDateTime.ofInstant(clock.instant().truncatedTo(ChronoUnit.SECONDS),
            clock.getZone());
        long id = repo.insertar(numero, cotizacionId, inicio, fin, emitidaEn);
        repo.marcarCotizacionEmitida(cotizacionId);
        return new PolizaVista(id, numero, "ACTIVE", inicio, fin, cotizaciones.detalle(cotizacionId, productorId));
    }

    /** E10: ajena o inexistente = 404. Persiste EXPIRED si hoy > fecha_fin (Manual 8.2, backend.md 5a). */
    @Transactional
    public PolizaVista detalle(long id, long productorId) {
        FilaPoliza p = repo.buscar(id, productorId).orElseThrow(PolizaService::noEncontrada);
        String estado = p.estado();
        if ("ACTIVE".equals(estado) && LocalDate.now(clock).isAfter(p.fechaFin())) {
            repo.marcarVencida(id);
            estado = "EXPIRED";
        }
        return new PolizaVista(p.id(), p.numero(), estado, p.fechaInicio(), p.fechaFin(),
            cotizaciones.detalle(p.cotizacionId(), productorId));
    }

    private static LocalDate fechaInicio(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAMPO_OBLIGATORIO", "Completá este campo",
                "fechaInicio");
        }
        try {
            return LocalDate.parse(texto.trim()); // ISO estricto: rechaza 2026-13-45 y 2027-02-29
        } catch (DateTimeException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO",
                "fechaInicio debe ser una fecha válida AAAA-MM-DD", "fechaInicio");
        }
    }

    public static ApiException noEncontrada() {
        return new ApiException(HttpStatus.NOT_FOUND, "POLIZA_NO_ENCONTRADA", "Póliza no encontrada", null);
    }
}
