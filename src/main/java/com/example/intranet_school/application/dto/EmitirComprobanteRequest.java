package com.example.intranet_school.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Pedido para emitir una boleta o factura por un pago ya cobrado. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmitirComprobanteRequest {
    /** BOLETA o FACTURA. */
    private String tipo;
    /** MATRICULA o PENSION. */
    private String origenTipo;
    private Long origenId;
    /** 1 DNI, 4 carné de extranjería, 6 RUC, - sin documento (solo boletas menores a S/ 700). */
    private String clienteTipoDocumento;
    private String clienteNumeroDocumento;
    private String clienteNombre;
    private String clienteDireccion;
    private String clienteEmail;
}
