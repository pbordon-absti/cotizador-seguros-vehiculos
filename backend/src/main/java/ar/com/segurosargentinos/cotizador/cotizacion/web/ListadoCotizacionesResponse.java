package ar.com.segurosargentinos.cotizador.cotizacion.web;

import ar.com.segurosargentinos.cotizador.cotizacion.domain.PaginaCotizaciones;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Listado paginado de "Mis cotizaciones" (api.md 2, D-23). */
public record ListadoCotizacionesResponse(List<Elemento> contenido, long page, int size, long totalElementos,
                                          long totalPaginas) {

    public record Elemento(long id, String numero, String creadaEn, String cliente, Vehiculo vehiculo,
                           String plan, BigDecimal totalMensual, String estado) {
    }

    public record Vehiculo(String tipo, String marca, String modelo) {
    }

    public static ListadoCotizacionesResponse de(PaginaCotizaciones p) {
        List<Elemento> elementos = p.contenido().stream()
            .map(r -> new Elemento(r.id(), r.numero(), r.creadaEn().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                r.cliente(), new Vehiculo(r.tipoVehiculo(), r.marca(), r.modelo()), r.plan(), r.totalMensual(),
                r.estado()))
            .toList();
        return new ListadoCotizacionesResponse(elementos, p.page(), p.size(), p.totalElementos(),
            p.totalPaginas());
    }
}
