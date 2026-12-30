package com.example.intranet_school.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Pago cobrado que todavía no tiene comprobante, con los datos sugeridos del cliente. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoPorFacturarDTO {
    private String origenTipo;
    private Long origenId;
    private Long estudianteId;
    private String estudianteNombre;
    private String concepto;
    private Double monto;
    private LocalDateTime fechaPago;
    private String sugeridoTipoDocumento;
    private String sugeridoNumeroDocumento;
    private String sugeridoNombre;
    private String sugeridoEmail;
}
