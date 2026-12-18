package com.example.intranet_school.domain.model;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnioLectivo {
    private Long id;
    private Integer anio;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Estado estado;
    private String descripcion;

    public enum Estado {
        PLANIFICACION, ACTIVO, CERRADO
    }
}
