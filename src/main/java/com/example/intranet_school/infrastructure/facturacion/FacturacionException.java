package com.example.intranet_school.infrastructure.facturacion;

/** El servicio de facturación no pudo emitir, anular o consultar el comprobante. */
public class FacturacionException extends IllegalStateException {
    public FacturacionException(String mensaje) {
        super(mensaje);
    }
}
