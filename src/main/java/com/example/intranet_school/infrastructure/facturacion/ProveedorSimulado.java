package com.example.intranet_school.infrastructure.facturacion;

/**
 * Emisión de prueba: no envía nada a SUNAT ni a ningún servicio. Es el modo de la demo
 * y el de cualquier copia que aún no tenga cuenta con un servicio de facturación.
 */
public class ProveedorSimulado implements ProveedorFacturacion {

    static final String AVISO = "Comprobante de prueba: no se envió a SUNAT y no tiene valor tributario.";

    @Override
    public String nombre() {
        return "SIMULADO";
    }

    @Override
    public ResultadoEmision emitir(SolicitudComprobante s) {
        return new ResultadoEmision(true, true, AVISO, null, null, null);
    }

    @Override
    public ResultadoEmision anular(boolean factura, String serie, int numero, String motivo) {
        return new ResultadoEmision(true, true, "Anulación de prueba: no se envió a SUNAT.", null, null, null);
    }

    @Override
    public ResultadoEmision consultar(boolean factura, String serie, int numero) {
        return new ResultadoEmision(true, true, AVISO, null, null, null);
    }
}
