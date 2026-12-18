package com.example.intranet_school.domain.ports.in;

import com.example.intranet_school.domain.model.Notificacion;
import java.util.List;

public interface NotificacionUseCase {
    Notificacion guardar(Notificacion notificacion);
    List<Notificacion> getMisNotificaciones(Long usuarioId);
    long contarNoLeidas(Long usuarioId);
    void marcarComoLeida(Long id);
    void marcarTodasComoLeidas(Long usuarioId);
}
