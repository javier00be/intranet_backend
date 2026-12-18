package com.example.intranet_school.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Rematrícula de un alumno que ya existe: se reutiliza su misma cuenta
 * y solo cambian el año, el grado, el nivel y (opcionalmente) la sección.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RematriculaRequest {
    @NotNull
    private Long estudianteId;
    @NotNull
    private Integer anio;
    @NotBlank
    private String nivel; // INICIAL | PRIMARIA | SECUNDARIA
    @NotNull
    @Min(1) @Max(6)
    private Integer grado;
    /** Si viene vacía se mantiene la sección actual del alumno. */
    private String seccion;
    @NotNull @PositiveOrZero
    private Double montoMatricula;
    @NotNull @PositiveOrZero
    private Double montoMensualidad;
    @Min(1) @Max(31)
    private Integer diaPago;
}
