package com.example.intranet_school.infrastructure.adapter.event;

import com.example.intranet_school.application.dto.NotificacionDTO;
import com.example.intranet_school.domain.event.AvisoPadresPublicadoEvent;
import com.example.intranet_school.domain.event.CalificacionRegistradaEvent;
import com.example.intranet_school.domain.event.RecordatorioPensionEvent;
import com.example.intranet_school.infrastructure.service.DestinatariosAvisoService;
import com.example.intranet_school.domain.event.PagoRegistradoEvent;
import com.example.intranet_school.domain.event.TareaPublicadaEvent;
import com.example.intranet_school.domain.model.Notificacion;
import com.example.intranet_school.domain.model.Padre;
import com.example.intranet_school.domain.ports.in.NotificacionUseCase;
import com.example.intranet_school.domain.ports.out.EstudianteRepositoryPort;
import com.example.intranet_school.domain.ports.out.PadreRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class NotificacionEventListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final PadreRepositoryPort padreRepositoryPort;
    private final EstudianteRepositoryPort estudianteRepositoryPort;
    private final NotificacionUseCase notificacionUseCase;
    private final DestinatariosAvisoService destinatariosAvisoService;

    @Async("notificacionExecutor")
    @EventListener
    public void onPagoRegistrado(PagoRegistradoEvent event) {
        List<Padre> padres = padreRepositoryPort.findByHijoId(event.estudianteId());
        Map<String, Object> datos = Map.of(
                "estudianteId", event.estudianteId(),
                "monto", event.monto(),
                "concepto", event.concepto()
        );
        String mensaje = "Pago registrado: " + event.concepto() + " por S/ " + event.monto();
        padres.forEach(padre -> persistirYEnviar(padre.getUsuario().getId(), "PAGO", mensaje, datos));
    }

    @Async("notificacionExecutor")
    @EventListener
    public void onCalificacionRegistrada(CalificacionRegistradaEvent event) {
        List<Padre> padres = padreRepositoryPort.findByHijoId(event.estudianteId());
        Map<String, Object> datos = Map.of(
                "estudianteId", event.estudianteId(),
                "cursoId", event.cursoId(),
                "valor", event.valor(),
                "tipo", event.tipo()
        );
        String mensaje = "Nueva calificación registrada: " + event.tipo() + " — " + event.valor();
        padres.forEach(padre -> persistirYEnviar(padre.getUsuario().getId(), "CALIFICACION", mensaje, datos));
        estudianteRepositoryPort.findById(event.estudianteId())
                .ifPresent(e -> persistirYEnviar(e.getUsuario().getId(), "CALIFICACION", mensaje, datos));
    }

    @Async("notificacionExecutor")
    @EventListener
    public void onTareaPublicada(TareaPublicadaEvent event) {
        Map<String, Object> datos = Map.of("cursoId", event.cursoId(), "titulo", event.titulo());
        String mensaje = "Nueva tarea publicada: " + event.titulo();
        estudianteRepositoryPort.findAll().stream()
                .filter(e -> e.getGrado() != null)
                .forEach(e -> persistirYEnviar(e.getUsuario().getId(), "TAREA", mensaje, datos));
    }

    @Async("notificacionExecutor")
    @EventListener
    public void onAvisoPadres(AvisoPadresPublicadoEvent event) {
        var c = event.comunicado();
        Map<String, Object> datos = Map.of("comunicadoId", c.getId(), "titulo", c.getTitulo());
        String mensaje = "Nuevo aviso del colegio: " + c.getTitulo();
        destinatariosAvisoService.padresDestinatarios(c).keySet()
                .forEach(usuarioId -> persistirYEnviar(usuarioId, "AVISO", mensaje, datos));
    }

    @Async("notificacionExecutor")
    @EventListener
    public void onRecordatorioPension(RecordatorioPensionEvent event) {
        Map<String, Object> datos = Map.of("estudianteId", event.estudianteId(), "deuda", event.deuda());
        event.usuariosPadres().forEach(usuarioId -> persistirYEnviar(usuarioId, "PENSION", event.mensaje(), datos));
    }

    private void persistirYEnviar(Long usuarioId, String tipo, String mensaje, Map<String, Object> datos) {
        Notificacion guardada = notificacionUseCase.guardar(
                Notificacion.builder()
                        .usuarioId(usuarioId)
                        .tipo(tipo)
                        .mensaje(mensaje)
                        .leida(false)
                        .timestamp(LocalDateTime.now())
                        .datos(datos)
                        .build()
        );
        NotificacionDTO dto = NotificacionDTO.builder()
                .id(guardada.getId())
                .tipo(guardada.getTipo())
                .mensaje(guardada.getMensaje())
                .leida(false)
                .timestamp(guardada.getTimestamp())
                .datos(guardada.getDatos())
                .build();
        messagingTemplate.convertAndSendToUser(usuarioId.toString(), "/queue/notificaciones", dto);
    }
}
