package com.example.intranet_school.infrastructure.adapter.pdf;

import com.example.intranet_school.application.dto.ReportesDTO;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class ReportesPdfRenderer {

    private static final Color INDIGO     = new Color(99,  102, 241);
    private static final Color GRAY_100   = new Color(243, 244, 246);
    private static final Color GRAY_200   = new Color(229, 231, 235);
    private static final Color GRAY_500   = new Color(107, 114, 128);
    private static final Color RED_100    = new Color(254, 226, 226);
    private static final Color RED_500    = new Color(239,  68,  68);
    private static final Color GREEN_500  = new Color( 16, 185, 129);
    private static final Color AMBER_500  = new Color(245, 158,  11);
    private static final Color NEAR_BLACK = new Color( 31,  41,  55);

    public byte[] render(ReportesDTO dto) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            Document doc = new Document(PageSize.A4, 40, 40, 60, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            writer.setPageEvent(new FooterEvent());
            doc.open();

            addTitle(doc);
            addSeparator(doc);
            addRendimiento(doc, dto);
            addPagos(doc, dto);
            addAsistencia(doc, dto);
            addAlertas(doc, dto);

            doc.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Error generando PDF de reportes", e);
        }
        return out.toByteArray();
    }

    // ─── sections ────────────────────────────────────────────

    private void addTitle(Document doc) throws DocumentException {
        Paragraph title = new Paragraph(
            "Centro de Reportes - Intranet Escolar",
            font(FontFactory.HELVETICA_BOLD, 18, INDIGO)
        );
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);

        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        Paragraph sub = new Paragraph(
            "Generado el " + fecha + " · Solo para uso interno",
            font(FontFactory.HELVETICA, 9, GRAY_500)
        );
        sub.setAlignment(Element.ALIGN_CENTER);
        sub.setSpacingAfter(10);
        doc.add(sub);
    }

    private void addSeparator(Document doc) throws DocumentException {
        PdfPTable sep = new PdfPTable(1);
        sep.setWidthPercentage(100);
        PdfPCell line = new PdfPCell(new Phrase(" "));
        line.setBackgroundColor(INDIGO);
        line.setBorder(Rectangle.NO_BORDER);
        line.setFixedHeight(2f);
        sep.addCell(line);
        sep.setSpacingAfter(14);
        doc.add(sep);
    }

    private void addRendimiento(Document doc, ReportesDTO dto) throws DocumentException {
        doc.add(sectionTitle("1. Rendimiento Academico por Grado"));
        if (dto.getRendimientoGrado() == null || dto.getRendimientoGrado().isEmpty()) {
            doc.add(emptyMsg("Sin datos de calificaciones disponibles."));
            return;
        }
        PdfPTable t = createTable(new float[]{3f, 1.5f, 2f}, "Grado / Nivel", "Promedio", "Estado");
        boolean alt = false;
        for (ReportesDTO.GradoPromedio g : dto.getRendimientoGrado()) {
            Color bg = alt ? GRAY_100 : Color.WHITE;
            addCell(t, g.getLabel(), false, bg, Element.ALIGN_LEFT, NEAR_BLACK);
            addCell(t, fmt(g.getPromedio()), true, bg, Element.ALIGN_CENTER, NEAR_BLACK);
            addEstadoNotaCell(t, g.getPromedio(), bg);
            alt = !alt;
        }
        t.setSpacingAfter(14);
        doc.add(t);
    }

    private void addPagos(Document doc, ReportesDTO dto) throws DocumentException {
        doc.add(sectionTitle("2. Estado de Pagos"));
        PdfPTable t = createTable(new float[]{2f, 3f, 1.5f}, "Estado", "Descripcion", "Cantidad");
        addCell(t, "Pagados",    true,  Color.WHITE, Element.ALIGN_LEFT, GREEN_500);
        addCell(t, "Al dia con sus cuotas",   false, Color.WHITE, Element.ALIGN_LEFT, NEAR_BLACK);
        addCell(t, String.valueOf(dto.getPagosPagados()),    true, Color.WHITE, Element.ALIGN_CENTER, NEAR_BLACK);
        addCell(t, "Pendientes", true,  GRAY_100,   Element.ALIGN_LEFT, AMBER_500);
        addCell(t, "Pendiente de pago",       false, GRAY_100,   Element.ALIGN_LEFT, NEAR_BLACK);
        addCell(t, String.valueOf(dto.getPagosPendientes()), true, GRAY_100,   Element.ALIGN_CENTER, NEAR_BLACK);
        addCell(t, "Vencidos",   true,  Color.WHITE, Element.ALIGN_LEFT, RED_500);
        addCell(t, "Fecha limite superada",   false, Color.WHITE, Element.ALIGN_LEFT, NEAR_BLACK);
        addCell(t, String.valueOf(dto.getPagosVencidos()),   true, Color.WHITE, Element.ALIGN_CENTER, NEAR_BLACK);
        t.setSpacingAfter(14);
        doc.add(t);
    }

    private void addAsistencia(Document doc, ReportesDTO dto) throws DocumentException {
        doc.add(sectionTitle("3. Asistencia Mensual"));
        if (dto.getAsistenciaMensual() == null || dto.getAsistenciaMensual().isEmpty()) {
            doc.add(emptyMsg("Sin datos de asistencia disponibles."));
            return;
        }
        PdfPTable t = createTable(new float[]{2f, 2f, 2f}, "Mes", "Porcentaje", "Estado");
        boolean alt = false;
        for (ReportesDTO.AsistenciaMes a : dto.getAsistenciaMensual()) {
            Color bg = alt ? GRAY_100 : Color.WHITE;
            addCell(t, a.getMes(), false, bg, Element.ALIGN_LEFT, NEAR_BLACK);
            addCell(t, a.getPorcentaje() + "%", true, bg, Element.ALIGN_CENTER, NEAR_BLACK);
            addEstadoAsistenciaCell(t, a.getPorcentaje(), bg);
            alt = !alt;
        }
        t.setSpacingAfter(14);
        doc.add(t);
    }

    private void addAlertas(Document doc, ReportesDTO dto) throws DocumentException {
        doc.add(sectionTitle("4. Alertas de Rendimiento Bajo"));
        if (dto.getAlertas() == null || dto.getAlertas().isEmpty()) {
            doc.add(emptyMsg("Sin estudiantes en riesgo. Excelente rendimiento general."));
            return;
        }
        PdfPTable t = createTable(new float[]{3f, 2f, 1.5f}, "Estudiante", "Grado", "Promedio");
        boolean alt = false;
        for (ReportesDTO.AlertaEstudiante a : dto.getAlertas()) {
            Color bg = alt ? GRAY_100 : Color.WHITE;
            addCell(t, a.getNombre(), false, bg, Element.ALIGN_LEFT, NEAR_BLACK);
            addCell(t, a.getGrado(),  false, bg, Element.ALIGN_LEFT, NEAR_BLACK);
            addCell(t, fmt(a.getPromedio()), true, RED_100, Element.ALIGN_CENTER, RED_500);
            alt = !alt;
        }
        t.setSpacingAfter(14);
        doc.add(t);
    }

    // ─── helpers ─────────────────────────────────────────────

    private void addEstadoNotaCell(PdfPTable t, double nota, Color bg) {
        if (nota >= 14) addCell(t, "Aprobado",  true, bg, Element.ALIGN_CENTER, GREEN_500);
        else if (nota >= 11) addCell(t, "Aceptable", true, bg, Element.ALIGN_CENTER, AMBER_500);
        else addCell(t, "En riesgo", true, bg, Element.ALIGN_CENTER, RED_500);
    }

    private void addEstadoAsistenciaCell(PdfPTable t, double pct, Color bg) {
        if (pct >= 80) addCell(t, "Buena",   true, bg, Element.ALIGN_CENTER, GREEN_500);
        else if (pct >= 60) addCell(t, "Regular", true, bg, Element.ALIGN_CENTER, AMBER_500);
        else addCell(t, "Critica", true, bg, Element.ALIGN_CENTER, RED_500);
    }

    private Paragraph sectionTitle(String text) {
        Paragraph p = new Paragraph(text, font(FontFactory.HELVETICA_BOLD, 11, INDIGO));
        p.setSpacingBefore(12);
        p.setSpacingAfter(6);
        return p;
    }

    private Paragraph emptyMsg(String text) {
        Paragraph p = new Paragraph(text, font(FontFactory.HELVETICA, 9, GRAY_500));
        p.setSpacingAfter(12);
        return p;
    }

    private PdfPTable createTable(float[] widths, String... headers) throws DocumentException {
        PdfPTable t = new PdfPTable(widths);
        t.setWidthPercentage(100);
        for (String h : headers) {
            PdfPCell c = new PdfPCell(new Phrase(h, font(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
            c.setBackgroundColor(INDIGO);
            c.setBorderColor(INDIGO);
            c.setPadding(6);
            t.addCell(c);
        }
        return t;
    }

    private void addCell(PdfPTable t, String text, boolean bold, Color bg, int align, Color textColor) {
        PdfPCell c = new PdfPCell(new Phrase(
            text != null ? text : "-",
            font(bold ? FontFactory.HELVETICA_BOLD : FontFactory.HELVETICA, 9, textColor)
        ));
        c.setBackgroundColor(bg);
        c.setBorderColor(GRAY_200);
        c.setPadding(5);
        c.setHorizontalAlignment(align);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        t.addCell(c);
    }

    private Font font(String name, int size, Color color) {
        return FontFactory.getFont(name, size, color);
    }

    private String fmt(double v) {
        return String.valueOf(Math.round(v * 10.0) / 10.0);
    }

    private static class FooterEvent extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Font f = FontFactory.getFont(FontFactory.HELVETICA, 7, new Color(156, 163, 175));
            ColumnText.showTextAligned(
                writer.getDirectContent(),
                Element.ALIGN_CENTER,
                new Phrase("Pagina " + writer.getPageNumber() + " - Intranet Escolar - Confidencial", f),
                (document.right() + document.left()) / 2f,
                document.bottom() - 15f,
                0
            );
        }
    }
}
