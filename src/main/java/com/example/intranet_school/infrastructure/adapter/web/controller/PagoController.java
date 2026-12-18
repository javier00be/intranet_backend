package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.PagoDTO;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Pago;
import com.example.intranet_school.domain.ports.in.PagoUseCase;
import com.example.intranet_school.infrastructure.adapter.web.security.DataSecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {
    private final PagoUseCase pagoUseCase;
    private final DataSecurityService dataSecurityService;

    @GetMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<List<PagoDTO>> getAllPagos() {
        return ResponseEntity.ok(pagoUseCase.getAllPagos().stream()
                .map(this::toDTO).collect(Collectors.toList()));
    }

    @GetMapping("/estudiante/{estudianteId}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PADRE')")
    public ResponseEntity<List<PagoDTO>> getPagosByEstudiante(
            @PathVariable Long estudianteId,
            Authentication auth) {
        if (!dataSecurityService.canAccessEstudiante(estudianteId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(pagoUseCase.getPagosByEstudiante(estudianteId).stream()
                .map(this::toDTO).collect(Collectors.toList()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PADRE')")
    public ResponseEntity<PagoDTO> createPago(@RequestBody PagoDTO dto, Authentication auth) {
        if (dto.getEstudianteId() == null) {
            return ResponseEntity.badRequest().build();
        }
        if (!dataSecurityService.canAccessEstudiante(dto.getEstudianteId(), auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Pago pago = toDomain(dto);
        if (dataSecurityService.isPadre(auth)) {
            // Un padre registra el pago como pendiente; solo el director puede marcarlo como pagado
            pago.setEstado(Pago.Estado.PENDIENTE);
        }
        return ResponseEntity.ok(toDTO(pagoUseCase.createPago(pago)));
    }

    private PagoDTO toDTO(Pago pago) {
        PagoDTO dto = new PagoDTO();
        dto.setId(pago.getId());
        dto.setMonto(pago.getMonto());
        dto.setConcepto(pago.getConcepto());
        dto.setFechaPago(pago.getFechaPago());
        dto.setEstado(pago.getEstado());
        dto.setMetodoPago(pago.getMetodoPago());
        if (pago.getEstudiante() != null) {
            dto.setEstudianteId(pago.getEstudiante().getId());
        }
        return dto;
    }

    private Pago toDomain(PagoDTO dto) {
        Pago pago = new Pago();
        pago.setId(dto.getId());
        pago.setMonto(dto.getMonto());
        pago.setConcepto(dto.getConcepto());
        pago.setFechaPago(dto.getFechaPago());
        pago.setEstado(dto.getEstado());
        pago.setMetodoPago(dto.getMetodoPago());
        if (dto.getEstudianteId() != null) {
            Estudiante estudiante = new Estudiante();
            estudiante.setId(dto.getEstudianteId());
            pago.setEstudiante(estudiante);
        }
        return pago;
    }
}
