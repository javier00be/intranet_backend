package com.example.intranet_school.infrastructure.facturacion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProveedorApisperuTest {

    private static final Emisor EMISOR = new Emisor("20123456789", "COLEGIO SOL SAC", "Colegio Sol",
            "Av. Sol 1", "150101", "LIMA", "LIMA", "LIMA");
    private MockRestServiceServer servidor;
    private ProveedorApisperu proveedor;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        proveedor = new ProveedorApisperu(builder, ProveedorApisperu.URL, "token-de-prueba", EMISOR);
    }

    private SolicitudComprobante boleta(AfectacionIgv af) {
        return new SolicitudComprobante(false, "B001", 5, LocalDate.of(2026, 4, 20), "1", "43210001",
                "ROBERTO PÉREZ", null, "Pensión de Marzo 2026 - Sofía Pérez", 150.0, af);
    }

    @Test
    void emiteUnaBoletaExoneradaConElFormatoDeApisperu() {
        servidor.expect(requestTo("https://facturacion.apisperu.com/api/v1/invoice/send"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-de-prueba"))
                .andExpect(jsonPath("$.tipoDoc").value("03"))
                .andExpect(jsonPath("$.serie").value("B001"))
                .andExpect(jsonPath("$.correlativo").value("5"))
                .andExpect(jsonPath("$.fechaEmision").value("2026-04-20T00:00:00-05:00"))
                .andExpect(jsonPath("$.company.ruc").value("20123456789"))
                .andExpect(jsonPath("$.company.address.ubigueo").value("150101"))
                .andExpect(jsonPath("$.client.numDoc").value("43210001"))
                .andExpect(jsonPath("$.mtoOperExoneradas").value(150.0))
                .andExpect(jsonPath("$.mtoIGV").value(0.0))
                .andExpect(jsonPath("$.mtoImpVenta").value(150.0))
                .andExpect(jsonPath("$.details[0].tipAfeIgv").value("20"))
                .andExpect(jsonPath("$.legends[0].value").value("SON CIENTO CINCUENTA CON 00/100 SOLES"))
                .andRespond(withSuccess("""
                        {"xml": "<xml/>", "hash": "abc",
                         "sunatResponse": {"success": true,
                           "cdrResponse": {"code": "0", "description": "La Boleta numero B001-5, ha sido aceptada"}}}
                        """, MediaType.APPLICATION_JSON));

        ResultadoEmision r = proveedor.emitir(boleta(AfectacionIgv.EXONERADO));

        servidor.verify();
        assertTrue(r.aceptado());
        assertFalse(r.simulado());
        assertEquals("abc", r.codigoHash());
        assertTrue(r.mensaje().contains("aceptada"));
    }

    @Test
    void separaElIgvCuandoEstaGravado() {
        servidor.expect(requestTo("https://facturacion.apisperu.com/api/v1/invoice/send"))
                .andExpect(jsonPath("$.mtoOperGravadas").value(127.12))
                .andExpect(jsonPath("$.mtoIGV").value(22.88))
                .andExpect(jsonPath("$.details[0].porcentajeIgv").value(18))
                .andRespond(withSuccess("{\"hash\": \"h\", \"sunatResponse\": {\"success\": true, \"cdrResponse\": {\"code\": \"0\", \"description\": \"ok\"}}}",
                        MediaType.APPLICATION_JSON));

        assertTrue(proveedor.emitir(boleta(AfectacionIgv.GRAVADO)).aceptado());
    }

    @Test
    void unRechazoDeSunatQuedaComoRechazado() {
        servidor.expect(requestTo("https://facturacion.apisperu.com/api/v1/invoice/send"))
                .andRespond(withSuccess("{\"hash\": \"h\", \"sunatResponse\": {\"success\": false, \"error\": {\"code\": \"2017\", \"message\": \"El numero de documento no es valido\"}}}",
                        MediaType.APPLICATION_JSON));

        ResultadoEmision r = proveedor.emitir(boleta(AfectacionIgv.EXONERADO));
        assertFalse(r.aceptado());
        assertTrue(r.mensaje().contains("2017"));
    }

    @Test
    void unTokenInvalidoSeVuelveUnErrorClaro() {
        servidor.expect(requestTo("https://facturacion.apisperu.com/api/v1/invoice/send"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        var e = assertThrows(FacturacionException.class, () -> proveedor.emitir(boleta(AfectacionIgv.EXONERADO)));
        assertTrue(e.getMessage().contains("APISPERU_TOKEN"));
    }

    @Test
    void anulaLasFacturasConLaBajaYLasBoletasConElResumen() {
        servidor.expect(requestTo("https://facturacion.apisperu.com/api/v1/voided/send"))
                .andExpect(jsonPath("$.details[0].tipoDoc").value("01"))
                .andExpect(jsonPath("$.details[0].desMotivoBaja").value("Error en el RUC"))
                .andRespond(withSuccess("{\"sunatResponse\": {\"success\": true, \"ticket\": \"123\"}}", MediaType.APPLICATION_JSON));
        servidor.expect(requestTo("https://facturacion.apisperu.com/api/v1/summary/send"))
                .andExpect(jsonPath("$.details[0].serieNro").value("B001-5"))
                .andExpect(jsonPath("$.details[0].estado").value("3"))
                .andRespond(withSuccess("{\"sunatResponse\": {\"success\": true, \"ticket\": \"456\"}}", MediaType.APPLICATION_JSON));

        ResultadoEmision f = proveedor.anular(true, "F001", 2, "Error en el RUC");
        ResultadoEmision b = proveedor.anular(false, "B001", 5, "Error");

        servidor.verify();
        assertNull(f.aceptado());
        assertTrue(f.mensaje().contains("123"));
        assertNull(b.aceptado());
    }
}
