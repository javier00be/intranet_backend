package com.example.intranet_school.domain.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Calificacion {
    private Long id;
    private Estudiante estudiante;
    private Curso curso;
    private Tarea tarea;
    private Double valor;
    private Tipo tipo;
    private LocalDateTime fecha;
    private String observaciones;
    private Profesor profesor;

    /** Escala vigesimal peruana: notas enteras del 0 al 20, se aprueba con 11. */
    public static final int NOTA_MINIMA = 0;
    public static final int NOTA_MAXIMA = 20;
    public static final int NOTA_APROBATORIA = 11;

    public static boolean esNotaValida(Double valor) {
        return valor != null
                && valor >= NOTA_MINIMA && valor <= NOTA_MAXIMA
                && valor == Math.rint(valor);
    }

    public boolean estaAprobada() {
        return valor != null && valor >= NOTA_APROBATORIA;
    }

    public enum Tipo {
        EXAMEN, TAREA, PARTICIPACION, PROYECTO
    }
}
