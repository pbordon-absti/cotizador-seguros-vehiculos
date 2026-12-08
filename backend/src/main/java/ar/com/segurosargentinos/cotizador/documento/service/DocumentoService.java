package ar.com.segurosargentinos.cotizador.documento.service;

import ar.com.segurosargentinos.cotizador.cotizacion.domain.CotizacionDetalle;
import ar.com.segurosargentinos.cotizador.cotizacion.service.CotizacionService;
import ar.com.segurosargentinos.cotizador.documento.GeneradorPdf;
import ar.com.segurosargentinos.cotizador.poliza.domain.PolizaVista;
import ar.com.segurosargentinos.cotizador.poliza.service.PolizaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * HU-22 (D-27): lee el detalle con las mismas reglas que la consulta (vencimiento aplicado, 404 si es ajeno o no
 * existe) y se lo pasa al generador. No es readOnly porque el detalle persiste el vencimiento (E3, backend.md 5a);
 * el PDF en si no cambia ningun dato (PD4).
 */
@Service
public class DocumentoService {

    /** Contenido y nombre de archivo ({@code numero + ".pdf"}). */
    public record Documento(byte[] contenido, String nombreArchivo) {
    }

    private final CotizacionService cotizaciones;
    private final PolizaService polizas;
    private final GeneradorPdf generador;

    public DocumentoService(CotizacionService cotizaciones, PolizaService polizas, GeneradorPdf generador) {
        this.cotizaciones = cotizaciones;
        this.polizas = polizas;
        this.generador = generador;
    }

    @Transactional
    public Documento pdfCotizacion(long id, long productorId) {
        CotizacionDetalle c = cotizaciones.detalle(id, productorId);
        return new Documento(generador.cotizacion(c), c.numero() + ".pdf");
    }

    @Transactional
    public Documento pdfPoliza(long id, long productorId) {
        PolizaVista p = polizas.detalle(id, productorId);
        return new Documento(generador.poliza(p), p.numero() + ".pdf");
    }
}
