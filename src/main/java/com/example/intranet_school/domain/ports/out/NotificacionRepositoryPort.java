package com.example.intranet_school.domain.ports.out;

import com.example.intranet_school.domain.model.Notificacion;
import java.util.List;

public interface NotificacionRepositoryPort {
    Notificacion save(Notificacion notificacion);
    List<Notificacion> findByUsuarioId(Long usuarioId);
    long countNoLeidasByUsuarioId(Long usuarioId);
    void markAsLeida(Long id);
    void markAllAsLeidasByUsuarioId(Long usuarioId);
}
