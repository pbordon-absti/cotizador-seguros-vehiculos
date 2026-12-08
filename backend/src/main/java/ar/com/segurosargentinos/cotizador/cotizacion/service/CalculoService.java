package ar.com.segurosargentinos.cotizador.cotizacion.service;

import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanTarifa;
import ar.com.segurosargentinos.cotizador.catalogo.domain.VersionDetalle;
import ar.com.segurosargentinos.cotizador.catalogo.service.CatalogoService;
import ar.com.segurosargentinos.cotizador.cliente.service.ClienteService;
import ar.com.segurosargentinos.cotizador.cliente.domain.ClienteConEdad;
import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.common.ParametroRepository;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.PedidoCotizacion;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResultadoCalculo;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResultadoComparacion;
import java.util.List;
import ar.com.segurosargentinos.cotizador.pricing.CalculadoraPrima;
import ar.com.segurosargentinos.cotizador.pricing.Prima;
import ar.com.segurosargentinos.cotizador.pricing.Valuacion;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * HU-05: valida y calcula sin guardar nada. Orden de validacion D-12 (backend.md 3): se corta en el primer error.
 * Ningun importe del cliente se usa salvo sumaAsegurada (D-04). No se registran datos del pedido en logs.
 */
@Service
public class CalculoService {

    private static final String OBLIGATORIO = "Completá este campo";

    private final ClienteService clientes;
    private final CatalogoService catalogo;
    private final ValuacionService valuacionService;
    private final ParametroRepository parametros;
    private final Clock clock;

    public CalculoService(ClienteService clientes, CatalogoService catalogo, ValuacionService valuacionService,
                          ParametroRepository parametros, Clock clock) {
        this.clientes = clientes;
        this.catalogo = catalogo;
        this.valuacionService = valuacionService;
        this.parametros = parametros;
        this.clock = clock;
    }

    /** Lo leido y validado en comun por calcular y comparar (D-12 sin plan para comparar, D-25). */
    private record Base(ClienteConEdad cliente, VersionDetalle version, int anio, String uso, String patente,
                        PlanTarifa plan, BigDecimal suma, Valuacion valuacion, BigDecimal factorGeo,
                        BigDecimal factorUso, BigDecimal factorAntiguedad, BigDecimal factorEdad,
                        BigDecimal impuestoPct) {
    }

    public ResultadoCalculo calcular(PedidoCotizacion p) {
        Base b = leerYValidar(p, true);
        Prima prima = CalculadoraPrima.calcular(b.suma(), b.plan().tasaMensual(), b.factorGeo(), b.factorUso(),
            b.factorAntiguedad(), b.factorEdad(), b.impuestoPct());
        return new ResultadoCalculo(b.cliente(), b.version(), b.anio(), b.uso(), b.patente(), b.plan(), b.suma(),
            b.valuacion(), prima, b.impuestoPct());
    }

    /** P6, D-25: lee y valida una sola vez y calcula los tres planes, en orden. No escribe nada. */
    public ResultadoComparacion comparar(PedidoCotizacion p) {
        Base b = leerYValidar(p, false);
        List<ResultadoComparacion.PlanPrima> planes = catalogo.planesTarifa().stream()
            .map(plan -> new ResultadoComparacion.PlanPrima(plan, CalculadoraPrima.calcular(b.suma(),
                plan.tasaMensual(), b.factorGeo(), b.factorUso(), b.factorAntiguedad(), b.factorEdad(),
                b.impuestoPct())))
            .toList();
        return new ResultadoComparacion(b.suma(), b.valuacion(), planes);
    }

    private Base leerYValidar(PedidoCotizacion p, boolean conPlan) {
        // 1. Obligatorios
        obligatorio(p.tipoDocumento(), "tipoDocumento");
        obligatorio(p.numeroDocumento(), "numeroDocumento");
        obligatorio(p.tipoVehiculo(), "tipoVehiculo");
        obligatorio(p.anioFabricacion(), "anioFabricacion");
        obligatorio(p.versionId(), "versionId");
        obligatorio(p.tipoUso(), "tipoUso");
        obligatorio(p.patente(), "patente");
        if (conPlan) {
            obligatorio(p.plan(), "plan");
        }
        obligatorio(p.sumaAsegurada(), "sumaAsegurada");

        // 2 y 3. Formato de documento (C3, C4) y cliente existente (C1)
        ClienteConEdad cliente = buscarCliente(p);

        // 4. Edad >= EDAD_MINIMA si es persona (C5)
        if (cliente.edad() != null && cliente.edad() < parametros.getInt("EDAD_MINIMA")) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "CLIENTE_MENOR_DE_EDAD",
                "El cliente debe ser mayor de " + parametros.getInt("EDAD_MINIMA") + " años", null);
        }

        // 5. Anio (V3), tipo (V1), version existente y del tipo, modelo disponible ese anio (V4)
        int anioActual = LocalDate.now(clock).getYear();
        int anioMinimo = parametros.getInt("ANIO_MINIMO");
        int anio = p.anioFabricacion();
        if (anio < anioMinimo || anio > anioActual) {
            throw invalido("anioFabricacion debe estar entre " + anioMinimo + " y " + anioActual,
                "anioFabricacion");
        }
        String tipo = p.tipoVehiculo().trim();
        if (!catalogo.esTipoValido(tipo)) {
            throw invalido("tipoVehiculo debe ser AUTO, MOTO, CAMIONETA o CAMION", "tipoVehiculo");
        }
        VersionDetalle version = catalogo.versionDetalle(p.versionId()).orElseThrow(() ->
            new ApiException(HttpStatus.NOT_FOUND, "VERSION_NO_ENCONTRADA", "Versión no encontrada", null));
        if (!version.tipoVehiculo().equals(tipo)) {
            throw invalido("La versión no corresponde al tipo de vehículo", "versionId");
        }
        if (version.disponibleDesde() > anio) {
            throw invalido("El modelo no estaba disponible en ese año", "anioFabricacion");
        }

        // 6. Uso permitido para el tipo (V5); un uso desconocido tampoco esta permitido
        String uso = p.tipoUso().trim();
        if (!catalogo.usoPermitido(tipo, uso)) {
            throw invalido("El uso no está permitido para el tipo de vehículo", "tipoUso");
        }
        BigDecimal factorUso = catalogo.factorUso(uso).orElseThrow();

        // 7. Patente (V6): se guarda en mayusculas
        String patente = p.patente().trim();
        if (!patente.matches("^[A-Za-z]{3}[0-9]{3}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PATENTE_INVALIDA",
                "La patente debe tener el formato ABC123", "patente");
        }
        patente = patente.toUpperCase(Locale.ROOT);

        // 8. Valuacion disponible (S6)
        if (version.valor0km() == null) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "SIN_VALUACION",
                "No hay valuación disponible para este vehículo", null);
        }
        int antiguedad = anioActual - anio; // V2: anio de fabricacion
        Valuacion valuacion = valuacionService.valuar(version.valor0km(), antiguedad);

        // 9. Plan existente (P1); comparar no lo valida (D-25)
        PlanTarifa plan = conPlan ? catalogo.plan(p.plan().trim()).orElseThrow(() ->
            invalido("El plan no existe", "plan")) : null;

        // 10. Suma dentro de [minima, maxima] inclusive (S5)
        // DEC-060: maximo 2 decimales; con mas se rechaza (no se redondea antes de validar ni de calcular)
        if (p.sumaAsegurada().stripTrailingZeros().scale() > 2) {
            throw invalido("La suma asegurada admite como máximo 2 decimales", "sumaAsegurada");
        }
        BigDecimal suma = p.sumaAsegurada().setScale(2, java.math.RoundingMode.UNNECESSARY);
        if (suma.compareTo(valuacion.minima()) < 0 || suma.compareTo(valuacion.maxima()) > 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "SUMA_FUERA_DE_RANGO",
                "La suma asegurada debe estar entre $ " + formatoImporte(valuacion.minima()) + " y $ "
                    + formatoImporte(valuacion.maxima()), "sumaAsegurada");
        }

        // Calculo (backend.md 4.3): factores desde las tablas; empresa sin edad = 1,00 (C7, Manual 7.6)
        BigDecimal factorGeo = catalogo.factorZona(cliente.cliente().ubicacion().zonaCodigo());
        BigDecimal factorAntiguedad = CalculadoraPrima.factorPorTramo(catalogo.tramosAntiguedad(), antiguedad);
        BigDecimal factorEdad = cliente.edad() == null ? new BigDecimal("1.00")
            : CalculadoraPrima.factorPorTramo(catalogo.tramosEdad(), cliente.edad());
        BigDecimal impuestoPct = parametros.getDecimal("IMPUESTO_PCT");
        return new Base(cliente, version, anio, uso, patente, plan, suma, valuacion, factorGeo, factorUso,
            factorAntiguedad, factorEdad, impuestoPct);
    }

    private ClienteConEdad buscarCliente(PedidoCotizacion p) {
        try {
            return clientes.buscar(p.tipoDocumento(), p.numeroDocumento());
        } catch (ApiException e) {
            if ("DOCUMENTO_INVALIDO".equals(e.error().codigo())) {
                // En este pedido el campo se llama numeroDocumento (en GET /clientes es "numero")
                throw new ApiException(e.status(), e.error().codigo(), e.error().mensaje(), "numeroDocumento");
            }
            throw e;
        }
    }

    private void obligatorio(Object valor, String campo) {
        if (valor == null || (valor instanceof String s && s.isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAMPO_OBLIGATORIO", OBLIGATORIO, campo);
        }
    }

    private ApiException invalido(String mensaje, String campo) {
        return new ApiException(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", mensaje, campo);
    }

    /** Api.md 3: punto de miles; sin decimales si son enteros. */
    static String formatoImporte(BigDecimal v) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.ROOT);
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        boolean entero = v.stripTrailingZeros().scale() <= 0;
        return new DecimalFormat(entero ? "#,##0" : "#,##0.00", simbolos).format(v);
    }
}
