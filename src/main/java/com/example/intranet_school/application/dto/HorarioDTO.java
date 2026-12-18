package com.example.intranet_school.application.dto;

import lombok.Data;

@Data
public class HorarioDTO {
    private Long id;
    private Long cursoId;
    private String cursoNombre;
    private Integer dia;
    private String horaInicio;
    private String horaFin;
    private String salon;
}
