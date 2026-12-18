package com.example.intranet_school.domain.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comunicado {

    private Long id;
    private String titulo;
    private String contenido;
    private Tipo tipo;
    private Audiencia audiencia;
    private Long autorId;
    private String autorNombre;
    private LocalDateTime fechaPublicacion;
    @Builder.Default
    private boolean activo = true;

    public enum Tipo {
        CIRCULAR, AVISO, COMUNICADO
    }

    public enum Audiencia {
        TODOS, PADRES, PROFESORES, ESTUDIANTES
    }
}
