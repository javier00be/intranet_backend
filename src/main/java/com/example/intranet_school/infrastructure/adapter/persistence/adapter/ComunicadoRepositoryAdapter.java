package com.example.intranet_school.infrastructure.adapter.persistence.adapter;

import com.example.intranet_school.domain.model.Comunicado;
import com.example.intranet_school.domain.ports.out.ComunicadoRepositoryPort;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.ComunicadoEntity;
import com.example.intranet_school.infrastructure.adapter.persistence.repository.ComunicadoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ComunicadoRepositoryAdapter implements ComunicadoRepositoryPort {

    private final ComunicadoJpaRepository repo;

    @Override
    public List<Comunicado> findAll() {
        return repo.findAllByOrderByFechaPublicacionDesc()
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Comunicado> findByAudiencias(List<Comunicado.Audiencia> audiencias) {
        return repo.findByAudienciaInOrderByFechaPublicacionDesc(audiencias)
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Comunicado> findById(Long id) {
        return repo.findById(id).map(this::toDomain);
    }

    @Override
    public Comunicado save(Comunicado comunicado) {
        return toDomain(repo.save(toEntity(comunicado)));
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }

    private Comunicado toDomain(ComunicadoEntity e) {
        return Comunicado.builder()
                .id(e.getId())
                .titulo(e.getTitulo())
                .contenido(e.getContenido())
                .tipo(e.getTipo())
                .audiencia(e.getAudiencia())
                .autorId(e.getAutorId())
                .autorNombre(e.getAutorNombre())
                .fechaPublicacion(e.getFechaPublicacion())
                .activo(e.isActivo())
                .nivel(e.getNivel())
                .grado(e.getGrado())
                .seccion(e.getSeccion())
                .build();
    }

    private ComunicadoEntity toEntity(Comunicado c) {
        return ComunicadoEntity.builder()
                .id(c.getId())
                .titulo(c.getTitulo())
                .contenido(c.getContenido())
                .tipo(c.getTipo())
                .audiencia(c.getAudiencia())
                .autorId(c.getAutorId())
                .autorNombre(c.getAutorNombre())
                .fechaPublicacion(c.getFechaPublicacion())
                .activo(c.isActivo())
                .nivel(c.getNivel())
                .grado(c.getGrado())
                .seccion(c.getSeccion())
                .build();
    }
}
