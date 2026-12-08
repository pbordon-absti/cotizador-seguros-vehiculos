package ar.com.segurosargentinos.cotizador.cotizacion.domain;

import java.util.List;

/** Pagina del listado (D-23): page desde 0; una pagina fuera de rango tiene contenido vacio. */
public record PaginaCotizaciones(List<ResumenCotizacion> contenido, long page, int size, long totalElementos,
                                 long totalPaginas) {
}
