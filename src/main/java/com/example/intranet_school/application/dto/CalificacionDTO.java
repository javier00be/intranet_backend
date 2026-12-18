package com.example.intranet_school.application.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalificacionDTO {
    private Long id;
    private Long estudianteId;
    private Long cursoId;
    private String cursoNombre;
    /** Nota en escala vigesimal: entero del 0 al 20. */
    @NotNull
    @DecimalMin("0")
    @DecimalMax("20")
    private Double valor;
    private String tipo;
    private LocalDateTime fecha;
    private String observaciones;
    private Long profesorId;
}
