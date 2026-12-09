package ar.com.segurosargentinos.cotizador.documento;

import ar.com.segurosargentinos.cotizador.cliente.domain.Cliente;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.CotizacionDetalle;
import ar.com.segurosargentinos.cotizador.cotizacion.domain.ResultadoCalculo;
import ar.com.segurosargentinos.cotizador.pricing.LineaDesglose;
import ar.com.segurosargentinos.cotizador.poliza.domain.PolizaVista;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfContentByte;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPCellEvent;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfTemplate;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

/**
 * D-27: arma el PDF a partir del detalle ya leido (PD2). No accede a datos: solo formatea (cabecera, pie y bloques
 * con Helvetica estandar). La fecha del pie sale del Clock inyectado.
 */
@Component
public class GeneradorPdf {

    static final String EMPRESA = "Seguros Argentinos S.A.";

    private static final Map<String, String> ESTADOS_COTIZACION = Map.of(
        "CALCULATED", "Calculada", "EXPIRED", "Vencida", "EMITTED", "Emitida");
    private static final Map<String, String> ESTADOS_POLIZA = Map.of("ACTIVE", "Activa", "EXPIRED", "Vencida");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Color AZUL = new Color(0x0b, 0x5c, 0xad);
    private static final Color AZUL_OSCURO = new Color(0x0a, 0x25, 0x40);
    private static final Color GRIS_FONDO = new Color(0xf4, 0xf6, 0xf9);
    private static final Color GRIS_BORDE = new Color(0xe5, 0xe9, 0xef);
    private static final Color GRIS_TEXTO = new Color(0x6b, 0x77, 0x85);
    private static final Color TINTA = new Color(0x1f, 0x29, 0x33);
    private static final Color VERDE = new Color(0x1e, 0x8e, 0x4e);
    private static final Color CELESTE = new Color(0xb8, 0xd4, 0xf0);

    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, Font.NORMAL, AZUL_OSCURO);
    private static final Font SECCION = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL, AZUL);
    private static final Font ETIQUETA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Font.NORMAL, GRIS_TEXTO);
    private static final Font VALOR = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, TINTA);
    private static final Font TH = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Font.NORMAL, Color.WHITE);
    private static final Font ETIQUETA_BLANCA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Font.NORMAL, CELESTE);
    private static final Font TOTAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Font.NORMAL, Color.WHITE);
    private static final Font IMPORTE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Font.NORMAL, AZUL_OSCURO);
    private static final Font PILL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL, Color.WHITE);

    private final Clock clock;

    public GeneradorPdf(Clock clock) {
        this.clock = clock;
    }

    public byte[] cotizacion(CotizacionDetalle c) {
        return generar("COTIZACIÓN", c.numero(), c.estado(),
            ESTADOS_COTIZACION.getOrDefault(c.estado(), c.estado()), doc -> {
                tarjeta(doc, "Datos del documento", 2, new String[][] {
                    {"Creación", fecha(c.creadaEn())}, {"Vencimiento", fecha(c.venceEl())}});
                datosComerciales(doc, c);
            });
    }

    public byte[] poliza(PolizaVista p) {
        return generar("PÓLIZA", p.numero(), p.estado(),
            ESTADOS_POLIZA.getOrDefault(p.estado(), p.estado()), doc -> {
                tarjeta(doc, "Datos del documento", 2, new String[][] {
                    {"Inicio", fecha(p.fechaInicio())}, {"Fin", fecha(p.fechaFin())},
                    {"Cotización de origen", p.cotizacion().numero()}, {"", ""}});
                datosComerciales(doc, p.cotizacion());
            });
    }

    private void datosComerciales(Document doc, CotizacionDetalle c) {
        ResultadoCalculo r = c.resultado();
        var v = r.version();
        tarjeta(doc, "Cliente", 1, new String[][] {{"Cliente", cliente(r)}});
        tarjeta(doc, "Vehículo", 1, new String[][] {
            {"Vehículo", v.marca() + " " + v.modelo() + " " + v.version() + " " + r.anioFabricacion() + " — "
                + r.patente()}});
        tarjeta(doc, "Plan y suma asegurada", 2, new String[][] {
            {"Plan", r.plan().nombre()}, {"Suma asegurada", pesos(r.sumaAsegurada())}});
        agregar(doc, new Paragraph("Desglose del cálculo", SECCION));
        PdfPTable desglose = new PdfPTable(new float[] {3, 1, 2});
        desglose.setWidthPercentage(100);
        desglose.setSpacingBefore(4);
        desglose.setSpacingAfter(12);
        th(desglose, "Concepto", Element.ALIGN_LEFT);
        th(desglose, "Factor", Element.ALIGN_RIGHT);
        th(desglose, "Importe", Element.ALIGN_RIGHT);
        int i = 0;
        for (LineaDesglose l : r.prima().desglose()) {
            Color fondo = i++ % 2 == 0 ? Color.WHITE : GRIS_FONDO;
            td(desglose, l.concepto(), Element.ALIGN_LEFT, fondo);
            td(desglose, l.factor() == null ? "" : numero(l.factor()), Element.ALIGN_RIGHT, fondo);
            td(desglose, pesos(l.importe()), Element.ALIGN_RIGHT, fondo);
        }
        agregar(doc, desglose);
        resumen(doc, r);
    }

    private static void resumen(Document doc, ResultadoCalculo r) {
        PdfPTable t = new PdfPTable(new float[] {3, 0.4f, 3, 0.4f, 5});
        t.setWidthPercentage(100);
        t.setSpacingBefore(4);
        t.addCell(caja("Prima mensual", pesos(r.prima().primaMensual()), false));
        t.addCell(hueco());
        t.addCell(caja("Impuestos", pesos(r.prima().impuestos()), false));
        t.addCell(hueco());
        t.addCell(caja("Total mensual", pesos(r.prima().totalMensual()), true));
        agregar(doc, t);
    }

    private static PdfPCell caja(String etiqueta, String importe, boolean principal) {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(12);
        c.setPaddingBottom(principal ? 14 : 10);
        c.setCellEvent(new CajaRedondeada(principal ? AZUL : GRIS_FONDO, principal ? AZUL : GRIS_BORDE, 8));
        Paragraph e = new Paragraph(etiqueta, principal ? ETIQUETA_BLANCA : ETIQUETA);
        e.setSpacingAfter(4);
        c.addElement(e);
        c.addElement(new Paragraph(importe, principal ? TOTAL : IMPORTE));
        return c;
    }

    private static PdfPCell hueco() {
        PdfPCell c = new PdfPCell(new Phrase(" "));
        c.setBorder(Rectangle.NO_BORDER);
        return c;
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

    private byte[] generar(String tipo, String numero, String estadoCodigo, String estadoTexto, Cuerpo cuerpo) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 92, 56);
        try {
            PdfWriter w = PdfWriter.getInstance(doc, out);
            w.setPageEvent(new CabeceraPie(tipo, numero, LocalDateTime.now(clock).format(FECHA_HORA)));
            doc.open();
            agregar(doc, titulo(numero, estadoCodigo, estadoTexto));
            cuerpo.escribir(doc);
            doc.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        }
        return out.toByteArray();
    }

    private static PdfPTable titulo(String numero, String estadoCodigo, String estadoTexto) {
        PdfPTable t = new PdfPTable(new float[] {300, 100, 115});
        t.setWidthPercentage(100);
        t.setSpacingAfter(14);
        PdfPCell n = new PdfPCell(new Phrase(numero, TITULO));
        n.setBorder(Rectangle.NO_BORDER);
        n.setPaddingLeft(0);
        n.setFixedHeight(32);
        n.setVerticalAlignment(Element.ALIGN_MIDDLE);
        t.addCell(n);
        PdfPCell pill = new PdfPCell(new Phrase(" "));
        pill.setBorder(Rectangle.NO_BORDER);
        pill.setCellEvent(new Pill(estadoTexto, colorEstado(estadoCodigo)));
        t.addCell(pill);
        t.addCell(hueco());
        return t;
    }

    private static Color colorEstado(String codigo) {
        return switch (codigo) {
            case "CALCULATED" -> AZUL;
            case "EMITTED", "ACTIVE" -> VERDE;
            default -> GRIS_TEXTO;
        };
    }

    /** Bloque con fondo gris, borde sutil, titulo y pares etiqueta/valor ({@code pares} pares por fila). */
    private static void tarjeta(Document doc, String titulo, int pares, String[][] filas) {
        // con un solo valor el titulo del bloque ya es su etiqueta: se omite la columna de etiqueta
        float[] anchos = pares == 1 ? new float[] {0.01f, 10} : new float[] {1.3f, 2, 1.3f, 2};
        PdfPTable interna = new PdfPTable(anchos);
        interna.setWidthPercentage(100);
        for (String[] f : filas) {
            PdfPCell k = new PdfPCell(new Phrase(pares == 1 ? "" : f[0], ETIQUETA));
            k.setBorder(Rectangle.NO_BORDER);
            k.setPadding(pares == 1 ? 0 : 3);
            k.setPaddingLeft(0);
            interna.addCell(k);
            PdfPCell val = new PdfPCell(new Phrase(f[1], VALOR));
            val.setBorder(Rectangle.NO_BORDER);
            val.setPadding(3);
            if (pares == 1) {
                val.setPaddingLeft(0);
            }
            interna.addCell(val);
        }
        PdfPCell caja = new PdfPCell();
        caja.setBorder(Rectangle.NO_BORDER);
        caja.setPadding(10);
        caja.setPaddingTop(8);
        caja.setCellEvent(new CajaRedondeada(GRIS_FONDO, GRIS_BORDE, 6));
        Paragraph t = new Paragraph(titulo, SECCION);
        t.setSpacingAfter(3);
        caja.addElement(t);
        caja.addElement(interna);
        PdfPTable externa = new PdfPTable(1);
        externa.setWidthPercentage(100);
        externa.setSpacingAfter(8);
        externa.addCell(caja);
        agregar(doc, externa);
    }

    private static void agregar(Document doc, Element e) {
        try {
            doc.add(e);
        } catch (DocumentException ex) {
            throw new IllegalStateException("No se pudo generar el PDF", ex);
        }
    }

    private static void th(PdfPTable t, String texto, int alineacion) {
        PdfPCell c = new PdfPCell(new Phrase(texto, TH));
        c.setHorizontalAlignment(alineacion);
        c.setBackgroundColor(AZUL);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(6);
        t.addCell(c);
    }

    private static void td(PdfPTable t, String texto, int alineacion, Color fondo) {
        PdfPCell c = new PdfPCell(new Phrase(texto, VALOR));
        c.setHorizontalAlignment(alineacion);
        c.setBackgroundColor(fondo);
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(GRIS_BORDE);
        c.setBorderWidth(0.5f);
        c.setPadding(6);
        t.addCell(c);
    }

    // ---- dibujo ----

    /** Rectangulo redondeado de fondo para una celda. */
    private static final class CajaRedondeada implements PdfPCellEvent {
        private final Color relleno;
        private final Color borde;
        private final float radio;

        CajaRedondeada(Color relleno, Color borde, float radio) {
            this.relleno = relleno;
            this.borde = borde;
            this.radio = radio;
        }

        @Override
        public void cellLayout(PdfPCell cell, Rectangle p, PdfContentByte[] canvases) {
            PdfContentByte cb = canvases[PdfPTable.BACKGROUNDCANVAS];
            cb.saveState();
            cb.setColorFill(relleno);
            cb.setColorStroke(borde);
            cb.setLineWidth(0.8f);
            cb.roundRectangle(p.getLeft() + 0.4f, p.getBottom() + 0.4f, p.getWidth() - 0.8f,
                p.getHeight() - 0.8f, radio);
            cb.fillStroke();
            cb.restoreState();
        }
    }

    /** "Pill" de estado: rectangulo redondeado con el texto exacto del estado, centrado en la celda. */
    private static final class Pill implements PdfPCellEvent {
        private final String texto;
        private final Color color;

        Pill(String texto, Color color) {
            this.texto = texto;
            this.color = color;
        }

        @Override
        public void cellLayout(PdfPCell cell, Rectangle p, PdfContentByte[] canvases) {
            float ancho = 84;
            float alto = 22;
            float x = p.getLeft() + 4;
            float y = (p.getBottom() + p.getTop()) / 2 - alto / 2;
            PdfContentByte fondo = canvases[PdfPTable.BACKGROUNDCANVAS];
            fondo.saveState();
            fondo.setColorFill(color);
            fondo.roundRectangle(x, y, ancho, alto, alto / 2);
            fondo.fill();
            fondo.restoreState();
            ColumnText.showTextAligned(canvases[PdfPTable.TEXTCANVAS], Element.ALIGN_CENTER,
                new Phrase(texto, PILL), x + ancho / 2, y + 7, 0);
        }
    }

    /** Cabecera (franja azul) y pie (linea, fecha de generacion, "Pagina X de Y") en todas las paginas. */
    private static final class CabeceraPie extends PdfPageEventHelper {
        private final String tipo;
        private final String numero;
        private final String generado;
        private PdfTemplate total;
        private BaseFont base;
        private BaseFont negrita;

        CabeceraPie(String tipo, String numero, String generado) {
            this.tipo = tipo;
            this.numero = numero;
            this.generado = generado;
        }

        @Override
        public void onOpenDocument(PdfWriter writer, Document document) {
            try {
                base = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, false);
                negrita = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, false);
            } catch (Exception e) {
                throw new IllegalStateException("No se pudo generar el PDF", e);
            }
            total = writer.getDirectContent().createTemplate(40, 12);
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            float ancho = document.getPageSize().getWidth();
            float alto = document.getPageSize().getHeight();
            float izq = document.leftMargin();
            float der = ancho - document.rightMargin();
            cb.saveState();
            cb.setColorFill(AZUL_OSCURO);
            cb.rectangle(0, alto - 64, ancho, 64);
            cb.fill();
            cb.setColorFill(AZUL);
            cb.rectangle(0, alto - 67, ancho, 3);
            cb.fill();
            texto(cb, negrita, 15, Color.WHITE, PdfContentByte.ALIGN_LEFT, EMPRESA, izq, alto - 31);
            texto(cb, base, 8, CELESTE, PdfContentByte.ALIGN_LEFT, "Cotizador de vehículos", izq, alto - 46);
            texto(cb, negrita, 8, CELESTE, PdfContentByte.ALIGN_RIGHT, tipo, der, alto - 28);
            texto(cb, negrita, 15, Color.WHITE, PdfContentByte.ALIGN_RIGHT, numero, der, alto - 46);
            cb.setColorStroke(GRIS_BORDE);
            cb.setLineWidth(0.8f);
            cb.moveTo(izq, 42);
            cb.lineTo(der, 42);
            cb.stroke();
            texto(cb, base, 8, GRIS_TEXTO, PdfContentByte.ALIGN_LEFT,
                EMPRESA + " · Documento generado el " + generado, izq, 28);
            String pagina = "Página " + writer.getPageNumber() + " de ";
            float x = der - 14 - base.getWidthPoint(pagina, 8);
            texto(cb, base, 8, GRIS_TEXTO, PdfContentByte.ALIGN_LEFT, pagina, x, 28);
            cb.addTemplate(total, der - 14, 28);
            cb.restoreState();
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            total.beginText();
            total.setFontAndSize(base, 8);
            total.setColorFill(GRIS_TEXTO);
            total.setTextMatrix(0, 0);
            total.showText(String.valueOf(writer.getPageNumber() - 1));
            total.endText();
        }

        private static void texto(PdfContentByte cb, BaseFont f, float tam, Color color, int alineacion, String s,
                                  float x, float y) {
            cb.beginText();
            cb.setFontAndSize(f, tam);
            cb.setColorFill(color);
            cb.showTextAligned(alineacion, s, x, y, 0);
            cb.endText();
        }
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
