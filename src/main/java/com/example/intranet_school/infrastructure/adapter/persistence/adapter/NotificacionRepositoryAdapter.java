package com.example.intranet_school.infrastructure.adapter.persistence.adapter;

import com.example.intranet_school.domain.model.Notificacion;
import com.example.intranet_school.domain.ports.out.NotificacionRepositoryPort;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.NotificacionEntity;
import com.example.intranet_school.infrastructure.adapter.persistence.repository.NotificacionJpaRepository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionRepositoryAdapter implements NotificacionRepositoryPort {

    private final NotificacionJpaRepository repo;
    private final ObjectMapper objectMapper;

    @Override
    public Notificacion save(Notificacion notificacion) {
        return toDomain(repo.save(toEntity(notificacion)));
    }

    @Override
    public List<Notificacion> findByUsuarioId(Long usuarioId) {
        return repo.findByUsuarioIdOrderByTimestampDesc(usuarioId)
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public long countNoLeidasByUsuarioId(Long usuarioId) {
        return repo.countByUsuarioIdAndLeidaFalse(usuarioId);
    }

    @Override
    public void markAsLeida(Long id) {
        repo.markAsLeida(id);
    }

    @Override
    public void markAllAsLeidasByUsuarioId(Long usuarioId) {
        repo.markAllAsLeidasByUsuarioId(usuarioId);
    }

    private Notificacion toDomain(NotificacionEntity e) {
        Map<String, Object> datos = Collections.emptyMap();
        if (e.getDatos() != null) {
            try {
                datos = objectMapper.readValue(e.getDatos(), new TypeReference<>() {});
            } catch (Exception ex) {
                log.warn("Error deserializando datos de notificacion {}", e.getId());
            }
        }
        return Notificacion.builder()
                .id(e.getId())
                .usuarioId(e.getUsuarioId())
                .tipo(e.getTipo())
                .mensaje(e.getMensaje())
                .leida(e.isLeida())
                .timestamp(e.getTimestamp())
                .datos(datos)
                .build();
    }

    private NotificacionEntity toEntity(Notificacion n) {
        String datosJson = null;
        if (n.getDatos() != null) {
            try {
                datosJson = objectMapper.writeValueAsString(n.getDatos());
            } catch (Exception ex) {
                log.warn("Error serializando datos de notificacion");
            }
        }
        return NotificacionEntity.builder()
                .id(n.getId())
                .usuarioId(n.getUsuarioId())
                .tipo(n.getTipo())
                .mensaje(n.getMensaje())
                .leida(n.isLeida())
                .timestamp(n.getTimestamp())
                .datos(datosJson)
                .build();
    }
}
