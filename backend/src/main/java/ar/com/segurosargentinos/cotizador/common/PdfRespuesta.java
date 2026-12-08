package ar.com.segurosargentinos.cotizador.common;

import ar.com.segurosargentinos.cotizador.documento.service.DocumentoService.Documento;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** Arma la respuesta HTTP de una descarga de PDF (HU-22): 200, application/pdf y attachment con el nombre. */
public final class PdfRespuesta {

    private PdfRespuesta() {
    }

    public static ResponseEntity<byte[]> de(Documento d) {
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(d.nombreArchivo()).build().toString())
            .body(d.contenido());
    }
}
