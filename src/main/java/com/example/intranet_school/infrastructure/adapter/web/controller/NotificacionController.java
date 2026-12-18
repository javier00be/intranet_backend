package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.NotificacionDTO;
import com.example.intranet_school.domain.model.Notificacion;
import com.example.intranet_school.domain.ports.in.NotificacionUseCase;
import com.example.intranet_school.infrastructure.adapter.web.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionUseCase notificacionUseCase;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<NotificacionDTO>> getMisNotificaciones(Authentication auth) {
        Long usuarioId = getUserId(auth);
        List<NotificacionDTO> result = notificacionUseCase.getMisNotificaciones(usuarioId)
                .stream().map(this::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/no-leidas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Long>> contarNoLeidas(Authentication auth) {
        Long usuarioId = getUserId(auth);
        return ResponseEntity.ok(Map.of("count", notificacionUseCase.contarNoLeidas(usuarioId)));
    }

    @PatchMapping("/{id}/leer")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id) {
        notificacionUseCase.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/leer-todas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> marcarTodasComoLeidas(Authentication auth) {
        notificacionUseCase.marcarTodasComoLeidas(getUserId(auth));
        return ResponseEntity.noContent().build();
    }

    private Long getUserId(Authentication auth) {
        return ((UserPrincipal) auth.getPrincipal()).getId();
    }

    private NotificacionDTO toDTO(Notificacion n) {
        return NotificacionDTO.builder()
                .id(n.getId())
                .tipo(n.getTipo())
                .mensaje(n.getMensaje())
                .leida(n.isLeida())
                .timestamp(n.getTimestamp())
                .datos(n.getDatos())
                .build();
    }
}
