package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.ComunicadoDTO;
import com.example.intranet_school.domain.model.Comunicado;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Padre;
import com.example.intranet_school.domain.ports.in.PadreUseCase;
import com.example.intranet_school.infrastructure.service.DestinatariosAvisoService;
import com.example.intranet_school.domain.ports.in.ComunicadoUseCase;
import com.example.intranet_school.infrastructure.adapter.web.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comunicados")
@RequiredArgsConstructor
public class ComunicadoController {

    private final ComunicadoUseCase comunicadoUseCase;
    private final DestinatariosAvisoService destinatariosAvisoService;
    private final PadreUseCase padreUseCase;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ComunicadoDTO>> getComunicados(Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        List<Comunicado> result = role.equals("DIRECTOR")
                ? comunicadoUseCase.getAll()
                : comunicadoUseCase.getForRole(role);
        if (role.equals("PADRE")) {
            // Un aviso para un grado o sección solo lo ven las familias de ese grupo.
            List<Estudiante> hijos = padreUseCase.getPadreByEmail(auth.getName())
                    .map(Padre::getHijos).orElse(List.of());
            result = result.stream().filter(c -> destinatariosAvisoService.padreLoVe(c, hijos)).toList();
        }
        return ResponseEntity.ok(result.stream().map(this::toDTO).collect(Collectors.toList()));
    }

    @PostMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ComunicadoDTO> create(@RequestBody ComunicadoDTO dto, Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        Comunicado comunicado = toDomain(dto);
        comunicado.setAutorId(principal.getId());
        comunicado.setAutorNombre(principal.getName());
        if (comunicado.getFechaPublicacion() == null) {
            comunicado.setFechaPublicacion(LocalDateTime.now());
        }
        Comunicado creado = comunicadoUseCase.create(comunicado);
        ComunicadoDTO respuesta = toDTO(creado);
        if (creado.isActivo() && creado.esParaPadres()) {
            respuesta.setFamiliasAvisadas(destinatariosAvisoService.padresDestinatarios(creado).size());
        }
        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ComunicadoDTO> update(@PathVariable Long id, @RequestBody ComunicadoDTO dto) {
        return ResponseEntity.ok(toDTO(comunicadoUseCase.update(id, toDomain(dto))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        comunicadoUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ComunicadoDTO toDTO(Comunicado c) {
        ComunicadoDTO dto = new ComunicadoDTO();
        dto.setId(c.getId());
        dto.setTitulo(c.getTitulo());
        dto.setContenido(c.getContenido());
        dto.setTipo(c.getTipo());
        dto.setAudiencia(c.getAudiencia());
        dto.setAutorId(c.getAutorId());
        dto.setAutorNombre(c.getAutorNombre());
        dto.setFechaPublicacion(c.getFechaPublicacion());
        dto.setActivo(c.isActivo());
        dto.setNivel(c.getNivel());
        dto.setGrado(c.getGrado());
        dto.setSeccion(c.getSeccion());
        return dto;
    }

    private Comunicado toDomain(ComunicadoDTO dto) {
        return Comunicado.builder()
                .id(dto.getId())
                .titulo(dto.getTitulo())
                .contenido(dto.getContenido())
                .tipo(dto.getTipo())
                .audiencia(dto.getAudiencia())
                .autorId(dto.getAutorId())
                .autorNombre(dto.getAutorNombre())
                .fechaPublicacion(dto.getFechaPublicacion())
                .activo(dto.isActivo())
                .nivel(dto.getNivel())
                .grado(dto.getGrado())
                .seccion(dto.getSeccion() == null || dto.getSeccion().isBlank() ? null : dto.getSeccion().trim().toUpperCase())
                .build();
    }
}
