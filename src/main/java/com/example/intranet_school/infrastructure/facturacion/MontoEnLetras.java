package com.example.intranet_school.infrastructure.facturacion;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Importe en letras para la leyenda que SUNAT pide en cada comprobante: "SON CIENTO CINCUENTA CON 00/100 SOLES". */
public final class MontoEnLetras {

    private static final String[] UNIDADES = {"", "UNO", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE", "OCHO", "NUEVE",
            "DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISÉIS", "DIECISIETE", "DIECIOCHO", "DIECINUEVE",
            "VEINTE", "VEINTIUNO", "VEINTIDÓS", "VEINTITRÉS", "VEINTICUATRO", "VEINTICINCO", "VEINTISÉIS", "VEINTISIETE",
            "VEINTIOCHO", "VEINTINUEVE"};
    private static final String[] DECENAS = {"", "", "", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA", "SETENTA", "OCHENTA", "NOVENTA"};
    private static final String[] CENTENAS = {"", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS", "QUINIENTOS",
            "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS"};

    private MontoEnLetras() { }

    public static String soles(double monto) {
        BigDecimal v = BigDecimal.valueOf(monto).setScale(2, RoundingMode.HALF_UP);
        long entero = v.longValue();
        int centimos = v.remainder(BigDecimal.ONE).movePointRight(2).intValue();
        return String.format("SON %s CON %02d/100 SOLES", entero == 0 ? "CERO" : enLetras(entero), centimos);
    }

    static String enLetras(long n) {
        if (n >= 1_000_000) {
            long millones = n / 1_000_000;
            String resto = n % 1_000_000 == 0 ? "" : " " + enLetras(n % 1_000_000);
            return (millones == 1 ? "UN MILLÓN" : apocopar(enLetras(millones)) + " MILLONES") + resto;
        }
        if (n >= 1000) {
            long miles = n / 1000;
            String resto = n % 1000 == 0 ? "" : " " + enLetras(n % 1000);
            return (miles == 1 ? "MIL" : apocopar(enLetras(miles)) + " MIL") + resto;
        }
        if (n == 100) return "CIEN";
        if (n >= 100) {
            String resto = n % 100 == 0 ? "" : " " + enLetras(n % 100);
            return CENTENAS[(int) (n / 100)] + resto;
        }
        if (n < 30) return UNIDADES[(int) n];
        int d = (int) (n / 10), u = (int) (n % 10);
        return DECENAS[d] + (u == 0 ? "" : " Y " + UNIDADES[u]);
    }

    /** "UNO" pasa a "UN" delante de MIL y MILLONES: "VEINTIÚN MIL", "UN MILLÓN". */
    private static String apocopar(String s) {
        if (s.endsWith("VEINTIUNO")) return s.substring(0, s.length() - 9) + "VEINTIÚN";
        if (s.endsWith("UNO")) return s.substring(0, s.length() - 3) + "UN";
        return s;
    }
}
