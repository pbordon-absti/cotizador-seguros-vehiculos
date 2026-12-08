package ar.com.segurosargentinos.cotizador.documento;

import ar.com.segurosargentinos.cotizador.cliente.domain.Cliente;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.CotizacionDetalle;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResultadoCalculo;
import ar.com.segurosargentinos.cotizador.pricing.LineaDesglose;
import ar.com.segurosargentinos.cotizador.poliza.domain.PolizaVista;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

/**
 * D-27: arma el PDF a partir del detalle ya leido (PD2). No accede a datos: solo formatea. Fuentes estandar
 * (Helvetica), encabezado con el nombre de la empresa como texto.
 */
@Component
public class GeneradorPdf {

    static final String EMPRESA = "Seguros Argentinos S.A.";

    private static final Map<String, String> ESTADOS_COTIZACION = Map.of(
        "CALCULATED", "Calculada", "EXPIRED", "Vencida", "EMITTED", "Emitida");
    private static final Map<String, String> ESTADOS_POLIZA = Map.of("ACTIVE", "Activa", "EXPIRED", "Vencida");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Font EMPRESA_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
    private static final Font SECCION = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font NEGRITA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 10);

    public byte[] cotizacion(CotizacionDetalle c) {
        return generar("Cotización " + c.numero(), docOut -> {
            tabla(docOut, new String[][] {
                {"Número", c.numero()},
                {"Estado", ESTADOS_COTIZACION.getOrDefault(c.estado(), c.estado())},
                {"Creación", fecha(c.creadaEn())},
                {"Vencimiento", fecha(c.venceEl())}});
            datosComerciales(docOut, c);
        });
    }

    public byte[] poliza(PolizaVista p) {
        return generar("Póliza " + p.numero(), docOut -> {
            tabla(docOut, new String[][] {
                {"Número", p.numero()},
                {"Estado", ESTADOS_POLIZA.getOrDefault(p.estado(), p.estado())},
                {"Inicio", fecha(p.fechaInicio())},
                {"Fin", fecha(p.fechaFin())},
                {"Cotización de origen", p.cotizacion().numero()}});
            datosComerciales(docOut, p.cotizacion());
        });
    }

    private void datosComerciales(Document doc, CotizacionDetalle c) {
        ResultadoCalculo r = c.resultado();
        var v = r.version();
        tabla(doc, new String[][] {
            {"Cliente", cliente(r)},
            {"Vehículo", v.marca() + " " + v.modelo() + " " + v.version() + " " + r.anioFabricacion() + " — "
                + r.patente()},
            {"Plan", r.plan().nombre()},
            {"Suma asegurada", pesos(r.sumaAsegurada())}});
        agregar(doc, new Paragraph("Desglose del cálculo", SECCION));
        PdfPTable desglose = new PdfPTable(new float[] {3, 1, 2});
        desglose.setWidthPercentage(100);
        desglose.setSpacingBefore(4);
        desglose.setSpacingAfter(8);
        encabezado(desglose, "Concepto", Element.ALIGN_LEFT);
        encabezado(desglose, "Factor", Element.ALIGN_RIGHT);
        encabezado(desglose, "Importe", Element.ALIGN_RIGHT);
        for (LineaDesglose l : r.prima().desglose()) {
            celda(desglose, l.concepto(), NORMAL, Element.ALIGN_LEFT);
            celda(desglose, l.factor() == null ? "" : numero(l.factor()), NORMAL, Element.ALIGN_RIGHT);
            celda(desglose, pesos(l.importe()), NORMAL, Element.ALIGN_RIGHT);
        }
        agregar(doc, desglose);
        tabla(doc, new String[][] {
            {"Prima mensual", pesos(r.prima().primaMensual())},
            {"Impuestos", pesos(r.prima().impuestos())},
            {"Total mensual", pesos(r.prima().totalMensual())}});
    }

    private static String cliente(ResultadoCalculo r) {
        Cliente c = r.cliente().cliente();
        String nombre = c.razonSocial() != null ? c.razonSocial()
            : ((c.nombre() == null ? "" : c.nombre()) + " " + (c.apellido() == null ? "" : c.apellido())).trim();
        return nombre + " (" + c.tipoDocumento() + " " + c.numeroDocumento() + ")";
    }

    // ---- armado ----

    private interface Cuerpo {
        void escribir(Document doc);
    }

    private byte[] generar(String titulo, Cuerpo cuerpo) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            agregar(doc, new Paragraph(EMPRESA, EMPRESA_FONT));
            Paragraph t = new Paragraph(titulo, TITULO);
            t.setSpacingBefore(8);
            t.setSpacingAfter(10);
            agregar(doc, t);
            cuerpo.escribir(doc);
            doc.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        }
        return out.toByteArray();
    }

    private static void agregar(Document doc, Element e) {
        try {
            doc.add(e);
        } catch (DocumentException ex) {
            throw new IllegalStateException("No se pudo generar el PDF", ex);
        }
    }

    private static void tabla(Document doc, String[][] filas) {
        PdfPTable t = new PdfPTable(new float[] {1, 3});
        t.setWidthPercentage(100);
        t.setSpacingAfter(8);
        for (String[] f : filas) {
            PdfPCell k = new PdfPCell(new Phrase(f[0], NEGRITA));
            k.setBorder(0);
            k.setPadding(3);
            t.addCell(k);
            PdfPCell val = new PdfPCell(new Phrase(f[1], NORMAL));
            val.setBorder(0);
            val.setPadding(3);
            t.addCell(val);
        }
        agregar(doc, t);
    }

    private static void encabezado(PdfPTable t, String texto, int alineacion) {
        celda(t, texto, NEGRITA, alineacion);
    }

    private static void celda(PdfPTable t, String texto, Font f, int alineacion) {
        PdfPCell c = new PdfPCell(new Phrase(texto, f));
        c.setHorizontalAlignment(alineacion);
        c.setPadding(4);
        t.addCell(c);
    }

    // ---- formatos (solo presentacion; los importes ya vienen calculados) ----

    static String pesos(BigDecimal v) {
        return "$ " + numero(v);
    }

    static String numero(BigDecimal v) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.ROOT);
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return new DecimalFormat("#,##0.00", s).format(v.setScale(2, RoundingMode.HALF_UP));
    }

    private static String fecha(LocalDate d) {
        return d.format(FECHA);
    }

    private static String fecha(OffsetDateTime d) {
        return d.toLocalDate().format(FECHA); // sin convertir zonas, como la pantalla
    }
}
