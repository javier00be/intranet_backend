package com.example.intranet_school.infrastructure.facturacion;

import java.util.Locale;

/**
 * Cómo se trata el IGV en las pensiones. Los servicios educativos suelen estar exonerados,
 * pero cada colegio debe confirmarlo con su contador; por eso es configurable.
 */
public enum AfectacionIgv {
    GRAVADO("10", "IGV", 18),
    EXONERADO("20", "EXO", 0),
    INAFECTO("30", "INA", 0);

    /** Código del catálogo 07 de SUNAT (tipo de afectación del IGV). */
    public final String codigoSunat;
    /** Nombre corto del tributo que piden los servicios de facturación. */
    public final String tributo;
    public final int porcentaje;

    AfectacionIgv(String codigoSunat, String tributo, int porcentaje) {
        this.codigoSunat = codigoSunat;
        this.tributo = tributo;
        this.porcentaje = porcentaje;
    }

    public static AfectacionIgv desde(String valor) {
        if (valor == null || valor.isBlank()) return EXONERADO;
        return valueOf(valor.trim().toUpperCase(Locale.ROOT));
    }

    /** Valor sin IGV de un precio final. */
    public double valorSinIgv(double total) {
        return this == GRAVADO ? total / 1.18 : total;
    }

    /** IGV contenido en un total (18 % solo si está gravado). */
    public double igvDe(double total) {
        return this == GRAVADO ? redondear(total - total / 1.18) : 0.0;
    }

    public static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
