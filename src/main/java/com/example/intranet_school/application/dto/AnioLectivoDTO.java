package com.example.intranet_school.application.dto;

import com.example.intranet_school.domain.model.AnioLectivo;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AnioLectivoDTO {
    private Long id;
    private Integer anio;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private AnioLectivo.Estado estado;
    private String descripcion;
}
