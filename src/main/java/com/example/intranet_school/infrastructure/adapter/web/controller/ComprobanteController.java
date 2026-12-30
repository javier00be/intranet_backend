package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.ComprobanteDTO;
import com.example.intranet_school.application.dto.EmitirComprobanteRequest;
import com.example.intranet_school.application.dto.PagoPorFacturarDTO;
import com.example.intranet_school.infrastructure.adapter.web.security.DataSecurityService;
import com.example.intranet_school.infrastructure.service.FacturacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Boletas y facturas electrónicas de los pagos del colegio. */
@RestController
@RequestMapping("/api/comprobantes")
@RequiredArgsConstructor
public class ComprobanteController {

    private final FacturacionService facturacionService;
    private final DataSecurityService dataSecurityService;

    /** Con qué servicio se emite y si es simulado (demo). */
    @GetMapping("/info")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PADRE', 'ESTUDIANTE')")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(facturacionService.info());
    }

    @GetMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<List<ComprobanteDTO>> listar() {
        return ResponseEntity.ok(facturacionService.listar());
    }

    /** Pagos cobrados que aún no tienen comprobante. */
    @GetMapping("/por-facturar")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<List<PagoPorFacturarDTO>> porFacturar() {
        return ResponseEntity.ok(facturacionService.porFacturar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PADRE', 'ESTUDIANTE')")
    public ResponseEntity<ComprobanteDTO> porId(@PathVariable Long id, Authentication auth) {
        return facturacionService.porId(id)
                .map(c -> c.getEstudianteId() != null && !dataSecurityService.canAccessEstudiante(c.getEstudianteId(), auth)
                        ? ResponseEntity.status(HttpStatus.FORBIDDEN).<ComprobanteDTO>build()
                        : ResponseEntity.ok(c))
                .orElse(ResponseEntity.notFound().build());
    }

    /** Comprobantes de un estudiante: el director, sus padres o el propio estudiante. */
    @GetMapping("/estudiante/{estudianteId}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PADRE', 'ESTUDIANTE')")
    public ResponseEntity<List<ComprobanteDTO>> deEstudiante(@PathVariable Long estudianteId, Authentication auth) {
        if (!dataSecurityService.canAccessEstudiante(estudianteId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(facturacionService.deEstudiante(estudianteId));
    }

    @PostMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ComprobanteDTO> emitir(@RequestBody EmitirComprobanteRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(facturacionService.emitir(req, auth.getName()));
    }

    @PostMapping("/{id}/actualizar")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ComprobanteDTO> actualizar(@PathVariable Long id) {
        return ResponseEntity.ok(facturacionService.actualizarEstado(id));
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ComprobanteDTO> anular(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(facturacionService.anular(id, body == null ? null : body.get("motivo")));
    }
}
