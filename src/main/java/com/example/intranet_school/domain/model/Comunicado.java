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

    /** Segmento opcional: si se indica, el aviso es solo para ese nivel, grado o sección. */
    private Estudiante.NivelEducativo nivel;
    private Integer grado;
    private String seccion;

    public boolean esParaPadres() {
        return audiencia == Audiencia.PADRES || audiencia == Audiencia.TODOS;
    }

    public boolean tieneSegmento() {
        return nivel != null || grado != null || (seccion != null && !seccion.isBlank());
    }

    /** Indica si el aviso le llega a la familia de este estudiante. */
    public boolean aplicaA(Estudiante e) {
        if (e == null) return false;
        if (nivel != null && nivel != e.getNivel()) return false;
        if (grado != null && !grado.equals(e.getGrado())) return false;
        return seccion == null || seccion.isBlank() || seccion.equalsIgnoreCase(e.getSeccion());
    }

    public enum Tipo {
        CIRCULAR, AVISO, COMUNICADO
    }

    public enum Audiencia {
        TODOS, PADRES, PROFESORES, ESTUDIANTES
    }
}
