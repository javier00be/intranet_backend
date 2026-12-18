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
