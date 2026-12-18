package com.example.intranet_school.infrastructure.adapter.persistence.adapter;

import com.example.intranet_school.domain.model.Curso;
import com.example.intranet_school.domain.model.Horario;
import com.example.intranet_school.domain.ports.out.HorarioRepositoryPort;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.CursoEntity;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.HorarioEntity;
import com.example.intranet_school.infrastructure.adapter.persistence.repository.HorarioJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class HorarioRepositoryAdapter implements HorarioRepositoryPort {

    private final HorarioJpaRepository repo;

    @Override
    public List<Horario> findAll() {
        return repo.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Horario> findByCursoId(Long cursoId) {
        return repo.findByCursoId(cursoId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Horario> findByDia(Integer dia) {
        return repo.findByDia(dia).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Horario save(Horario horario) {
        return toDomain(repo.save(toEntity(horario)));
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }

    private Horario toDomain(HorarioEntity e) {
        Curso curso = new Curso();
        if (e.getCurso() != null) {
            curso.setId(e.getCurso().getId());
            curso.setNombre(e.getCurso().getNombre());
        }
        return Horario.builder()
                .id(e.getId())
                .curso(curso)
                .dia(e.getDia())
                .horaInicio(e.getHoraInicio())
                .horaFin(e.getHoraFin())
                .salon(e.getSalon())
                .build();
    }

    private HorarioEntity toEntity(Horario h) {
        CursoEntity cursoEntity = new CursoEntity();
        if (h.getCurso() != null) {
            cursoEntity.setId(h.getCurso().getId());
        }
        return HorarioEntity.builder()
                .id(h.getId())
                .curso(cursoEntity)
                .dia(h.getDia())
                .horaInicio(h.getHoraInicio())
                .horaFin(h.getHoraFin())
                .salon(h.getSalon())
                .build();
    }
}
