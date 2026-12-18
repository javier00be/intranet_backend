package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.AnioLectivoDTO;
import com.example.intranet_school.domain.model.AnioLectivo;
import com.example.intranet_school.domain.ports.in.AnioLectivoUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/anios-lectivos")
@RequiredArgsConstructor
public class AnioLectivoController {

    private final AnioLectivoUseCase anioLectivoUseCase;

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PROFESOR')")
    public ResponseEntity<List<AnioLectivoDTO>> getAll() {
        return ResponseEntity.ok(
                anioLectivoUseCase.getAll().stream().map(this::toDTO).collect(Collectors.toList())
        );
    }

    @GetMapping("/activo")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AnioLectivoDTO> getActivo() {
        return anioLectivoUseCase.getActivo()
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<AnioLectivoDTO> create(@RequestBody AnioLectivoDTO dto) {
        return ResponseEntity.ok(toDTO(anioLectivoUseCase.create(toDomain(dto))));
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<?> activar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(toDTO(anioLectivoUseCase.activar(id)));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/cerrar")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<AnioLectivoDTO> cerrar(@PathVariable Long id) {
        return ResponseEntity.ok(toDTO(anioLectivoUseCase.cerrar(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            anioLectivoUseCase.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    private AnioLectivoDTO toDTO(AnioLectivo a) {
        AnioLectivoDTO dto = new AnioLectivoDTO();
        dto.setId(a.getId());
        dto.setAnio(a.getAnio());
        dto.setFechaInicio(a.getFechaInicio());
        dto.setFechaFin(a.getFechaFin());
        dto.setEstado(a.getEstado());
        dto.setDescripcion(a.getDescripcion());
        return dto;
    }

    private AnioLectivo toDomain(AnioLectivoDTO dto) {
        return AnioLectivo.builder()
                .id(dto.getId())
                .anio(dto.getAnio())
                .fechaInicio(dto.getFechaInicio())
                .fechaFin(dto.getFechaFin())
                .estado(dto.getEstado())
                .descripcion(dto.getDescripcion())
                .build();
    }
}
