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

class ProveedorApisunatTest {

    private MockRestServiceServer servidor;
    private ProveedorApisunat proveedor;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        proveedor = new ProveedorApisunat(builder, ProveedorApisunat.URL_SANDBOX, "token-de-prueba");
    }

    private SolicitudComprobante boleta(AfectacionIgv afectacion) {
        return new SolicitudComprobante(false, "B001", 5, LocalDate.of(2026, 4, 20), "1", "43210001",
                "ROBERTO PÉREZ", null, "Pensión de Marzo 2026 - Sofía Pérez", 150.0, afectacion);
    }

    @Test
    void emiteUnaBoletaExoneradaConElFormatoDeApisunat() {
        servidor.expect(requestTo("https://sandbox.apisunat.pe/api/v3/documents"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-de-prueba"))
                .andExpect(jsonPath("$.documento").value("boleta"))
                .andExpect(jsonPath("$.serie").value("B001"))
                .andExpect(jsonPath("$.numero").value(5))
                .andExpect(jsonPath("$.fecha_de_emision").value("2026-04-20"))
                .andExpect(jsonPath("$.cliente_tipo_de_documento").value("1"))
                .andExpect(jsonPath("$.cliente_direccion").value("-"))
                .andExpect(jsonPath("$.items[0].codigo_tipo_afectacion_igv").value("20"))
                .andExpect(jsonPath("$.items[0].nombre_tributo").value("EXO"))
                .andExpect(jsonPath("$.items[0].valor_unitario").value("150"))
                .andExpect(jsonPath("$.total").value("150"))
                .andRespond(withSuccess("""
                        {"success": true, "message": "Boleta B001-5 emitida correctamente",
                         "payload": {"estado": "PENDIENTE", "hash": "abc", "xml": "https://x/xml", "cdr": null,
                                     "pdf": {"ticket": "https://x/ticket"}}}
                        """, MediaType.APPLICATION_JSON));

        ResultadoEmision r = proveedor.emitir(boleta(AfectacionIgv.EXONERADO));

        servidor.verify();
        assertNull(r.aceptado());
        assertFalse(r.simulado());
        assertEquals("https://x/ticket", r.enlacePdf());
        assertEquals("abc", r.codigoHash());
    }

    @Test
    void separaElIgvCuandoEstaGravado() {
        servidor.expect(requestTo("https://sandbox.apisunat.pe/api/v3/documents"))
                .andExpect(jsonPath("$.items[0].valor_unitario").value("127.118644"))
                .andExpect(jsonPath("$.items[0].porcentaje_igv").value("18"))
                .andExpect(jsonPath("$.items[0].codigo_tipo_afectacion_igv").value("10"))
                .andRespond(withSuccess("{\"success\": true, \"payload\": {\"estado\": \"ACEPTADO\", \"pdf\": {\"a4\": \"https://x/a4\"}}}",
                        MediaType.APPLICATION_JSON));

        ResultadoEmision r = proveedor.emitir(boleta(AfectacionIgv.GRAVADO));

        assertTrue(r.aceptado());
        assertEquals("https://x/a4", r.enlacePdf());
    }

    @Test
    void unRechazoDelServicioSeVuelveUnErrorClaro() {
        servidor.expect(requestTo("https://sandbox.apisunat.pe/api/v3/documents"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"success\": false, \"message\": \"El documento B001-5 fue emitido anteriormente\"}"));

        var e = assertThrows(FacturacionException.class, () -> proveedor.emitir(boleta(AfectacionIgv.EXONERADO)));
        assertTrue(e.getMessage().contains("emitido anteriormente"));
    }

    @Test
    void anulaLasBoletasConElResumenDiarioYLasFacturasConLaBaja() {
        servidor.expect(requestTo("https://sandbox.apisunat.pe/api/v3/daily-summary"))
                .andExpect(jsonPath("$.documento").value("resumen_diario"))
                .andExpect(jsonPath("$.documentos_afectados[0].accion_resumen").value("anular"))
                .andRespond(withSuccess("{\"success\": true, \"payload\": {\"estado\": \"PENDIENTE\"}}", MediaType.APPLICATION_JSON));
        servidor.expect(requestTo("https://sandbox.apisunat.pe/api/v3/voided"))
                .andExpect(jsonPath("$.documento").value("comunicacion_baja"))
                .andExpect(jsonPath("$.documento_afectado.serie").value("F001"))
                .andRespond(withSuccess("{\"success\": true, \"payload\": {\"estado\": \"ACEPTADO\"}}", MediaType.APPLICATION_JSON));

        assertNull(proveedor.anular(false, "B001", 5, "Error").aceptado());
        assertTrue(proveedor.anular(true, "F001", 2, "Error").aceptado());
        servidor.verify();
    }
}
