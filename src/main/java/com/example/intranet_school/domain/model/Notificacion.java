package com.example.intranet_school.domain.model;

import lombok.*;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notificacion {
    private Long id;
    private Long usuarioId;
    private String tipo;
    private String mensaje;
    private boolean leida;
    private LocalDateTime timestamp;
    private Map<String, Object> datos;
}
