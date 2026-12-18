package com.example.intranet_school.infrastructure.adapter.persistence.adapter;

import com.example.intranet_school.domain.model.AnioLectivo;
import com.example.intranet_school.domain.ports.out.AnioLectivoRepositoryPort;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.AnioLectivoEntity;
import com.example.intranet_school.infrastructure.adapter.persistence.repository.AnioLectivoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AnioLectivoRepositoryAdapter implements AnioLectivoRepositoryPort {

    private final AnioLectivoJpaRepository repo;

    @Override
    public List<AnioLectivo> findAll() {
        return repo.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<AnioLectivo> findById(Long id) {
        return repo.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<AnioLectivo> findActivo() {
        return repo.findByEstado(AnioLectivo.Estado.ACTIVO).map(this::toDomain);
    }

    @Override
    public AnioLectivo save(AnioLectivo anioLectivo) {
        return toDomain(repo.save(toEntity(anioLectivo)));
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }

    private AnioLectivo toDomain(AnioLectivoEntity e) {
        return AnioLectivo.builder()
                .id(e.getId())
                .anio(e.getAnio())
                .fechaInicio(e.getFechaInicio())
                .fechaFin(e.getFechaFin())
                .estado(e.getEstado())
                .descripcion(e.getDescripcion())
                .build();
    }

    private AnioLectivoEntity toEntity(AnioLectivo a) {
        return AnioLectivoEntity.builder()
                .id(a.getId())
                .anio(a.getAnio())
                .fechaInicio(a.getFechaInicio())
                .fechaFin(a.getFechaFin())
                .estado(a.getEstado())
                .descripcion(a.getDescripcion())
                .build();
    }
}
