package com.example.intranet_school.infrastructure.facturacion;

/**
 * Datos del colegio como emisor ante SUNAT. APIsPeru los pide en cada comprobante;
 * APISUNAT los toma de la empresa registrada en su panel.
 */
public record Emisor(
        String ruc,
        String razonSocial,
        String nombreComercial,
        String direccion,
        String ubigeo,
        String departamento,
        String provincia,
        String distrito) {
}
