package ar.com.segurosargentinos.cotizador.catalogo.service;

import ar.com.segurosargentinos.cotizador.catalogo.domain.Opcion;
import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanCobertura;
import ar.com.segurosargentinos.cotizador.catalogo.domain.Uso;
import ar.com.segurosargentinos.cotizador.catalogo.repository.CatalogoRepository;
import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.common.ParametroRepository;
import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanTarifa;
import ar.com.segurosargentinos.cotizador.catalogo.domain.VersionDetalle;
import ar.com.segurosargentinos.cotizador.pricing.Tramo;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Manual V1, V3 a V5, P2: catalogo en cascada (solo lectura). */
@Service
public class CatalogoService {

    private static final Set<String> TIPOS = Set.of("AUTO", "MOTO", "CAMIONETA", "CAMION");
    private static final List<String> ORDEN_USOS = List.of("PARTICULAR", "COMERCIAL", "TRANSPORTE_CARGA",
        "TRANSPORTE_PASAJEROS", "AGRICOLA", "TAXI_REMIS", "DELIVERY");
    private static final List<String> ORDEN_PLANES = List.of("RC", "TERCEROS_COMPLETO", "TODO_RIESGO");

    private final CatalogoRepository repo;
    private final Clock clock;
    private final ParametroRepository parametros;

    public CatalogoService(CatalogoRepository repo, Clock clock, ParametroRepository parametros) {
        this.repo = repo;
        this.clock = clock;
        this.parametros = parametros;
    }

    public List<Opcion> marcas(String tipo, String anio) {
        String t = validarTipo(tipo);
        return repo.marcas(t, validarAnio(anio));
    }

    public List<Opcion> modelos(String tipo, String anio, String marcaId) {
        String t = validarTipo(tipo);
        int a = validarAnio(anio);
        return repo.modelos(t, a, validarId(marcaId, "marcaId"));
    }

    public List<Opcion> versiones(String modeloId) {
        long id = validarId(modeloId, "modeloId");
        if (!repo.existeModelo(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "MODELO_NO_ENCONTRADO", "Modelo no encontrado", null);
        }
        return repo.versiones(id);
    }

    public java.util.Optional<ar.com.segurosargentinos.cotizador.catalogo.domain.VersionValuable> versionValuable(
            long versionId) {
        return repo.versionValuable(versionId);
    }

    /** V1: tipo de vehiculo conocido. */
    public boolean esTipoValido(String tipo) {
        return tipo != null && TIPOS.contains(tipo);
    }

    public java.util.Optional<VersionDetalle> versionDetalle(long versionId) {
        return repo.versionDetalle(versionId);
    }

    /** V5: el uso esta permitido para el tipo (un uso desconocido tampoco lo esta). */
    public boolean usoPermitido(String tipo, String uso) {
        return repo.usoPermitido(tipo, uso);
    }

    public java.util.Optional<BigDecimal> factorUso(String uso) {
        return repo.factorUso(uso);
    }

    /** C7: la zona de un cliente siempre existe (clave foranea); si no, es un error interno. */
    public BigDecimal factorZona(String zona) {
        return repo.factorZona(zona).orElseThrow(() -> new IllegalStateException("Zona sin factor: " + zona));
    }

    public java.util.Optional<PlanTarifa> plan(String codigo) {
        return repo.plan(codigo);
    }

    /** Los tres planes con su tasa, en el orden RC, TERCEROS_COMPLETO, TODO_RIESGO (P6). */
    public List<PlanTarifa> planesTarifa() {
        return ORDEN_PLANES.stream().map(c -> repo.plan(c).orElseThrow(
            () -> new IllegalStateException("Plan sin datos: " + c))).toList();
    }

    public List<Tramo> tramosAntiguedad() {
        return repo.tramosAntiguedad();
    }

    public List<Tramo> tramosEdad() {
        return repo.tramosEdad();
    }

    public List<Uso> usos(String tipo) {
        return repo.usosPermitidos(validarTipo(tipo)).stream()
            .sorted(Comparator.comparingInt(u -> ORDEN_USOS.indexOf(u.codigo()))).toList();
    }

    public List<PlanCobertura> planes() {
        return repo.planes().stream()
            .sorted(Comparator.comparingInt(p -> ORDEN_PLANES.indexOf(p.codigo()))).toList();
    }

    private String validarTipo(String tipo) {
        if (tipo == null || !TIPOS.contains(tipo.trim())) {
            throw invalido("tipo debe ser AUTO, MOTO, CAMIONETA o CAMION", "tipo");
        }
        return tipo.trim();
    }

    /** V3: entre ANIO_MINIMO (tabla parametro, D-21) y el anio actual. */
    private int validarAnio(String anio) {
        int anioMinimo = parametros.getInt("ANIO_MINIMO");
        int actual = LocalDate.now(clock).getYear();
        int a;
        try {
            a = Integer.parseInt(anio == null ? "" : anio.trim());
        } catch (NumberFormatException e) {
            throw invalido("anio debe ser numérico", "anio");
        }
        if (a < anioMinimo || a > actual) {
            throw invalido("anio debe estar entre " + anioMinimo + " y " + actual, "anio");
        }
        return a;
    }

    private long validarId(String valor, String campo) {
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
