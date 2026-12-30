package com.example.intranet_school.infrastructure.facturacion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MontoEnLetrasTest {

    @Test
    void escribeLosImportesComoPideSunat() {
        assertEquals("SON CIENTO CINCUENTA CON 00/100 SOLES", MontoEnLetras.soles(150));
        assertEquals("SON CIEN CON 00/100 SOLES", MontoEnLetras.soles(100));
        assertEquals("SON DOSCIENTOS CINCUENTA Y CINCO CON 50/100 SOLES", MontoEnLetras.soles(255.5));
        assertEquals("SON VEINTIUNO CON 00/100 SOLES", MontoEnLetras.soles(21));
        assertEquals("SON MIL DOSCIENTOS CON 00/100 SOLES", MontoEnLetras.soles(1200));
        assertEquals("SON VEINTIÚN MIL CON 00/100 SOLES", MontoEnLetras.soles(21000));
        assertEquals("SON UN MILLÓN CON 99/100 SOLES", MontoEnLetras.soles(1_000_000.99));
        assertEquals("SON CERO CON 50/100 SOLES", MontoEnLetras.soles(0.5));
    }
}
