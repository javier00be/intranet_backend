package com.example.intranet_school.application.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Estado de cuenta de un estudiante: matrícula y pensiones del año, con totales. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadoCuentaDTO {
    private Long estudianteId;
    private String estudianteNombre;
    private String nivel;
    private Integer grado;
    private String seccion;
    private Integer anio;
    private List<Movimiento> movimientos;
    private Double totalPagado;
    private Double totalPendiente;   // aún no vence
    private Double totalVencido;     // ya pasó la fecha de vencimiento
    private Double totalEnRevision;  // la familia subió un comprobante
    private LocalDate proximoVencimiento;
    private Integer cuotasVencidas;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Movimiento {
        private Long id;
        private String tipo;        // MATRICULA o PENSION
        private String concepto;    // "Matrícula 2026", "Pensión de marzo 2026"
        private Double monto;
        private String estado;      // PAGADO, EN_REVISION, PENDIENTE, VENCIDO
        private LocalDate fechaVencimiento;
        private LocalDateTime fechaPago;
    }
}
