package com.example.intranet_school.infrastructure.facturacion;

/**
 * Servicio externo que emite los comprobantes ante SUNAT (un OSE o PSE).
 * Si algo falla antes de crear el comprobante, lanza {@link FacturacionException}
 * y el número no se consume.
 */
public interface ProveedorFacturacion {

    String nombre();

    ResultadoEmision emitir(SolicitudComprobante solicitud);

    ResultadoEmision anular(boolean factura, String serie, int numero, String motivo);

    ResultadoEmision consultar(boolean factura, String serie, int numero);
}
