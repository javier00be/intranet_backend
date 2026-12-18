package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.HorarioDTO;
import com.example.intranet_school.domain.model.Curso;
import com.example.intranet_school.domain.model.Horario;
import com.example.intranet_school.domain.ports.in.HorarioUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
public class HorarioController {

    private final HorarioUseCase horarioUseCase;

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'PROFESOR', 'PADRE', 'ESTUDIANTE')")
    public ResponseEntity<List<HorarioDTO>> getAll(
            @RequestParam(required = false) Long cursoId,
            @RequestParam(required = false) Integer dia) {
        List<Horario> result;
        if (cursoId != null) {
            result = horarioUseCase.getHorariosByCurso(cursoId);
        } else if (dia != null) {
            result = horarioUseCase.getHorariosByDia(dia);
        } else {
            result = horarioUseCase.getAllHorarios();
        }
        return ResponseEntity.ok(result.stream().map(this::toDTO).collect(Collectors.toList()));
    }

    @PostMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<HorarioDTO> create(@RequestBody HorarioDTO dto) {
        return ResponseEntity.ok(toDTO(horarioUseCase.createHorario(toDomain(dto))));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<HorarioDTO> update(@PathVariable Long id, @RequestBody HorarioDTO dto) {
        return ResponseEntity.ok(toDTO(horarioUseCase.updateHorario(id, toDomain(dto))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        horarioUseCase.deleteHorario(id);
        return ResponseEntity.noContent().build();
    }

    private HorarioDTO toDTO(Horario h) {
        HorarioDTO dto = new HorarioDTO();
        dto.setId(h.getId());
        dto.setDia(h.getDia());
        dto.setHoraInicio(h.getHoraInicio());
        dto.setHoraFin(h.getHoraFin());
        dto.setSalon(h.getSalon());
        if (h.getCurso() != null) {
            dto.setCursoId(h.getCurso().getId());
            dto.setCursoNombre(h.getCurso().getNombre());
        }
        return dto;
    }

    private Horario toDomain(HorarioDTO dto) {
        Curso curso = new Curso();
        curso.setId(dto.getCursoId());
        return Horario.builder()
                .id(dto.getId())
                .curso(curso)
                .dia(dto.getDia())
                .horaInicio(dto.getHoraInicio())
                .horaFin(dto.getHoraFin())
                .salon(dto.getSalon())
                .build();
    }
}
