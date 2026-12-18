package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.Notificacion;
import com.example.intranet_school.domain.ports.out.NotificacionRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacionServiceImplTest {

    @Mock NotificacionRepositoryPort notificacionRepositoryPort;
    @InjectMocks NotificacionServiceImpl notificacionService;

    @Test
    void guardar_delegatesToPort() {
        Notificacion notif = Notificacion.builder().tipo("PAGO").mensaje("Test").build();
        when(notificacionRepositoryPort.save(notif)).thenReturn(notif);

        Notificacion result = notificacionService.guardar(notif);

        assertSame(notif, result);
        verify(notificacionRepositoryPort).save(notif);
    }

    @Test
    void getMisNotificaciones_returnsListForUsuario() {
        List<Notificacion> notifs = List.of(
                Notificacion.builder().id(1L).usuarioId(3L).timestamp(LocalDateTime.now()).build(),
                Notificacion.builder().id(2L).usuarioId(3L).timestamp(LocalDateTime.now().minusMinutes(5)).build()
        );
        when(notificacionRepositoryPort.findByUsuarioId(3L)).thenReturn(notifs);

        List<Notificacion> result = notificacionService.getMisNotificaciones(3L);

        assertEquals(2, result.size());
        verify(notificacionRepositoryPort).findByUsuarioId(3L);
    }

    @Test
    void contarNoLeidas_returnsCount() {
        when(notificacionRepositoryPort.countNoLeidasByUsuarioId(3L)).thenReturn(5L);

        long count = notificacionService.contarNoLeidas(3L);

        assertEquals(5L, count);
    }

    @Test
    void marcarComoLeida_delegatesToPort() {
        notificacionService.marcarComoLeida(7L);
        verify(notificacionRepositoryPort).markAsLeida(7L);
    }

    @Test
    void marcarTodasComoLeidas_delegatesToPort() {
        notificacionService.marcarTodasComoLeidas(3L);
        verify(notificacionRepositoryPort).markAllAsLeidasByUsuarioId(3L);
    }
}
