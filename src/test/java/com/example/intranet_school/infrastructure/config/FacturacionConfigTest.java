package com.example.intranet_school.infrastructure.config;

import com.example.intranet_school.infrastructure.config.FacturacionConfig.Ajustes;
import com.example.intranet_school.infrastructure.facturacion.Emisor;
import com.example.intranet_school.infrastructure.facturacion.ProveedorApisperu;
import com.example.intranet_school.infrastructure.facturacion.ProveedorApisunat;
import com.example.intranet_school.infrastructure.facturacion.ProveedorSimulado;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;

class FacturacionConfigTest {

    private static final Emisor EMISOR = new Emisor("20123456789", "COLEGIO SOL SAC", "", "Av. Sol 1", "150101", "LIMA", "LIMA", "LIMA");
    private static final Emisor SIN_EMISOR = new Emisor("", "", "", "", "", "", "", "");

    private static Ajustes ajustes(String proveedor, String tokenLucode, String tokenApisperu, Emisor emisor) {
        return new Ajustes(proveedor, tokenLucode, "sandbox", tokenApisperu, emisor);
    }

    @Test
    void laDemoSiempreSimulaAunqueHayaProveedor() {
        assertInstanceOf(ProveedorSimulado.class,
                FacturacionConfig.elegir(ajustes("apisperu", "", "token", EMISOR), true, RestClient.builder()));
    }

    @Test
    void sinConfiguracionEsSimulado() {
        assertInstanceOf(ProveedorSimulado.class,
                FacturacionConfig.elegir(ajustes("", "", "", SIN_EMISOR), false, RestClient.builder()));
    }

    @Test
    void lucodeNecesitaSuToken() {
        assertThrows(IllegalStateException.class,
                () -> FacturacionConfig.elegir(ajustes("lucode", " ", "", SIN_EMISOR), false, RestClient.builder()));
        assertInstanceOf(ProveedorApisunat.class,
                FacturacionConfig.elegir(ajustes("lucode", "abc", "", SIN_EMISOR), false, RestClient.builder()));
        assertInstanceOf(ProveedorApisunat.class,
                FacturacionConfig.elegir(ajustes("apisunat", "abc", "", SIN_EMISOR), false, RestClient.builder()));
    }

    @Test
    void apisperuNecesitaTokenYLosDatosDelEmisor() {
        var e = assertThrows(IllegalStateException.class,
                () -> FacturacionConfig.elegir(ajustes("apisperu", "", "abc", SIN_EMISOR), false, RestClient.builder()));
        assertTrue(e.getMessage().contains("FACTURACION_RUC"));
        assertThrows(IllegalStateException.class,
                () -> FacturacionConfig.elegir(ajustes("apisperu", "", "", EMISOR), false, RestClient.builder()));
        assertInstanceOf(ProveedorApisperu.class,
                FacturacionConfig.elegir(ajustes("apisperu", "", "abc", EMISOR), false, RestClient.builder()));
    }

    @Test
    void rechazaUnProveedorDesconocido() {
        assertThrows(IllegalStateException.class,
                () -> FacturacionConfig.elegir(ajustes("otro", "", "", SIN_EMISOR), false, RestClient.builder()));
    }
}
