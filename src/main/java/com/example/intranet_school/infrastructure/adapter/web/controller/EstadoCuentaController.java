package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.EstadoCuentaDTO;
import com.example.intranet_school.infrastructure.adapter.web.security.DataSecurityService;
import com.example.intranet_school.infrastructure.service.EstadoCuentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Estado de cuenta (matrícula y pensiones) y recordatorios de pensión a las familias. */
@RestController
@RequestMapping("/api/estado-cuenta")
@RequiredArgsConstructor
public class EstadoCuentaController {

    private final EstadoCuentaService estadoCuentaService;
    private final DataSecurityService dataSecurityService;

    /** Resumen de todos los estudiantes, con lo vencido primero. */
    @GetMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<List<EstadoCuentaDTO>> resumen() {
        return ResponseEntity.ok(estadoCuentaService.resumenGeneral());
    }

    /** Estado de cuenta de un estudiante: el director, sus padres o el propio estudiante. */
    @GetMapping("/estudiante/{estudianteId}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PADRE', 'ESTUDIANTE')")
    public ResponseEntity<EstadoCuentaDTO> deEstudiante(@PathVariable Long estudianteId, Authentication auth) {
        if (!dataSecurityService.canAccessEstudiante(estudianteId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return estadoCuentaService.estadoDe(estudianteId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Envía el recordatorio de pensión a las familias. Sin lista, se envía a todas las que
     * tienen cuotas vencidas. Responde cuántos estudiantes y familias recibieron el aviso.
     */
    @PostMapping("/recordatorios")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<Map<String, Integer>> recordatorios(@RequestBody(required = false) Map<String, List<Long>> body) {
        List<Long> ids = body == null ? List.of() : body.getOrDefault("estudianteIds", List.of());
        return ResponseEntity.ok(estadoCuentaService.enviarRecordatorios(ids));
    }
}
