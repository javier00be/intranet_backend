package com.example.intranet_school.infrastructure.config;

import com.example.intranet_school.infrastructure.facturacion.ProveedorApisunat;
import com.example.intranet_school.infrastructure.facturacion.ProveedorSimulado;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;

class FacturacionConfigTest {

    @Test
    void laDemoSiempreSimulaAunqueHayaProveedor() {
        assertInstanceOf(ProveedorSimulado.class,
                FacturacionConfig.elegir("apisunat", "token", "produccion", true, RestClient.builder()));
    }

    @Test
    void sinConfiguracionEsSimulado() {
        assertInstanceOf(ProveedorSimulado.class,
                FacturacionConfig.elegir("", "", "", false, RestClient.builder()));
    }

    @Test
    void apisunatNecesitaToken() {
        assertThrows(IllegalStateException.class,
                () -> FacturacionConfig.elegir("apisunat", " ", "sandbox", false, RestClient.builder()));
        assertInstanceOf(ProveedorApisunat.class,
                FacturacionConfig.elegir("apisunat", "abc", "sandbox", false, RestClient.builder()));
    }

    @Test
    void rechazaUnProveedorDesconocido() {
        assertThrows(IllegalStateException.class,
                () -> FacturacionConfig.elegir("otro", "", "", false, RestClient.builder()));
    }
}
