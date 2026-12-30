package com.example.intranet_school.infrastructure.facturacion;

import java.time.LocalDate;

/**
 * Datos que se envían al servicio de facturación para emitir una boleta o factura.
 * El tipo de documento del cliente usa los códigos de SUNAT: 1 DNI, 4 carné de extranjería,
 * 6 RUC y "-" para una boleta sin documento.
 */
public record SolicitudComprobante(
        boolean factura,
        String serie,
        int numero,
        LocalDate fechaEmision,
        String clienteTipoDocumento,
        String clienteNumeroDocumento,
        String clienteNombre,
        String clienteDireccion,
        String descripcion,
        double total,
        AfectacionIgv afectacion) {
}
