package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.Notificacion;
import com.example.intranet_school.domain.ports.in.NotificacionUseCase;
import com.example.intranet_school.domain.ports.out.NotificacionRepositoryPort;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class NotificacionServiceImpl implements NotificacionUseCase {

    private final NotificacionRepositoryPort notificacionRepositoryPort;

    @Override
    public Notificacion guardar(Notificacion notificacion) {
        return notificacionRepositoryPort.save(notificacion);
    }

    @Override
    public List<Notificacion> getMisNotificaciones(Long usuarioId) {
        return notificacionRepositoryPort.findByUsuarioId(usuarioId);
    }

    @Override
    public long contarNoLeidas(Long usuarioId) {
        return notificacionRepositoryPort.countNoLeidasByUsuarioId(usuarioId);
    }

    @Override
    public void marcarComoLeida(Long id) {
        notificacionRepositoryPort.markAsLeida(id);
    }

    @Override
    public void marcarTodasComoLeidas(Long usuarioId) {
        notificacionRepositoryPort.markAllAsLeidasByUsuarioId(usuarioId);
    }
}
