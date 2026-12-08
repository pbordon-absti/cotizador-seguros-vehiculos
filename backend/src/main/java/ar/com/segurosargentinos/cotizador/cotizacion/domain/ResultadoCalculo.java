package ar.com.segurosargentinos.cotizador.cotizacion.domain;

import ar.com.segurosargentinos.cotizador.catalogo.domain.PlanTarifa;
import ar.com.segurosargentinos.cotizador.catalogo.domain.VersionDetalle;
import ar.com.segurosargentinos.cotizador.cliente.service.ClienteService.ClienteConEdad;
import ar.com.segurosargentinos.cotizador.pricing.Prima;
import ar.com.segurosargentinos.cotizador.pricing.Valuacion;
import java.math.BigDecimal;

/** Todo lo que calcular devuelve (y guardar necesitara persistir, Q2). La patente ya va en mayusculas. */
public record ResultadoCalculo(ClienteConEdad cliente, VersionDetalle version, int anioFabricacion,
                               String tipoUso, String patente, PlanTarifa plan, BigDecimal sumaAsegurada,
                               Valuacion valuacion, Prima prima, BigDecimal porcentajeImpuesto) {
}
