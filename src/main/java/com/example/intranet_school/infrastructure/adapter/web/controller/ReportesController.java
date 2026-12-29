package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.ReportesDTO;
import com.example.intranet_school.domain.ports.in.ReportesUseCase;
import com.example.intranet_school.infrastructure.adapter.pdf.ReportesPdfRenderer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.infrastructure.service.SiagieExportService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReportesController {

    private final ReportesUseCase      reportesUseCase;
    private final ReportesPdfRenderer  reportesPdfRenderer;
    private final SiagieExportService  siagieExportService;

    @org.springframework.beans.factory.annotation.Value("${app.colegio.nombre:Colegio}")
    private String nombreColegio;

    /**
     * Notas de una sección listas para pasar al SIAGIE (CSV que abre en Excel).
     * Ejemplo: /api/reportes/siagie?nivel=PRIMARIA&grado=3&seccion=A&desde=2026-03-01&hasta=2026-05-15&periodo=I Bimestre
     */
    @GetMapping("/siagie")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PROFESOR')")
    public ResponseEntity<byte[]> exportarSiagie(
            @org.springframework.web.bind.annotation.RequestParam Estudiante.NivelEducativo nivel,
            @org.springframework.web.bind.annotation.RequestParam Integer grado,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String seccion,
            @org.springframework.web.bind.annotation.RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate desde,
            @org.springframework.web.bind.annotation.RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate hasta,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String periodo) {
        byte[] csv = siagieExportService.exportarCsv(
                new SiagieExportService.Filtro(nivel, grado, seccion, desde, hasta, periodo), nombreColegio);
        String filename = "notas-siagie-" + nivel.name().toLowerCase() + "-" + grado
                + (seccion == null || seccion.isBlank() ? "" : "-" + seccion.trim().toLowerCase()) + ".csv";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
        return ResponseEntity.ok().headers(headers).body(csv);
    }

    @GetMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ReportesDTO> getReportes() {
        return ResponseEntity.ok(reportesUseCase.getReportes());
    }

    @GetMapping("/pdf")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<byte[]> getReportesPdf() {
        ReportesDTO dto = reportesUseCase.getReportes();
        byte[] pdf = reportesPdfRenderer.render(dto);

        String filename = "reporte-director-"
            + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            + ".pdf";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
            ContentDisposition.attachment().filename(filename).build()
        );

        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
