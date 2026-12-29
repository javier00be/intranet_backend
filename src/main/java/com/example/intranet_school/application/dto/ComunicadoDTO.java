package com.example.intranet_school.application.dto;

import com.example.intranet_school.domain.model.Comunicado;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ComunicadoDTO {
    private Long id;
    private String titulo;
    private String contenido;
    private Comunicado.Tipo tipo;
    private Comunicado.Audiencia audiencia;
    private com.example.intranet_school.domain.model.Estudiante.NivelEducativo nivel;
    private Integer grado;
    private String seccion;
    /** Solo de salida: a cuántas familias se avisó al publicar. */
    private Integer familiasAvisadas;
    private Long autorId;
    private String autorNombre;
    private LocalDateTime fechaPublicacion;
    private boolean activo;
}
