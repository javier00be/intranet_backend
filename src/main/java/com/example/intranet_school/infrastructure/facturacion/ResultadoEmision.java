package com.example.intranet_school.infrastructure.facturacion;

/**
 * Respuesta del servicio de facturación.
 *
 * @param aceptado true si SUNAT lo aceptó, false si lo rechazó, null si aún no responde
 */
public record ResultadoEmision(
        Boolean aceptado,
        boolean simulado,
        String mensaje,
        String enlacePdf,
        String enlaceXml,
        String codigoHash) {
}
