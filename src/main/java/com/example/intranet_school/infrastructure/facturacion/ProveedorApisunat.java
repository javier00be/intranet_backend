package com.example.intranet_school.infrastructure.facturacion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Emisión por APISUNAT (Lucode), un PSE: recibe el comprobante en JSON, arma el XML, lo firma
 * con su certificado y lo envía a SUNAT. Tiene un entorno de pruebas (sandbox) que no envía
 * nada a SUNAT y uno de producción. El token es propio de cada RUC.
 */
@Slf4j
public class ProveedorApisunat implements ProveedorFacturacion {

    public static final String URL_SANDBOX = "https://sandbox.apisunat.pe";
    public static final String URL_PRODUCCION = "https://app.apisunat.pe";

    private final RestClient http;

    public ProveedorApisunat(RestClient.Builder builder, String baseUrl, String token) {
        this.http = builder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + token)
                .build();
    }

    @Override
    public String nombre() {
        return "APISUNAT";
    }

    @Override
    public ResultadoEmision emitir(SolicitudComprobante s) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("unidad_de_medida", "ZZ"); // servicio
        item.put("descripcion", s.descripcion());
        item.put("cantidad", "1");
        item.put("valor_unitario", decimal(s.afectacion().valorSinIgv(s.total()), 6));
        item.put("porcentaje_igv", String.valueOf(s.afectacion().porcentaje));
        item.put("codigo_tipo_afectacion_igv", s.afectacion().codigoSunat);
        item.put("nombre_tributo", s.afectacion().tributo);

        boolean sinDocumento = "-".equals(s.clienteTipoDocumento());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("documento", s.factura() ? "factura" : "boleta");
        body.put("serie", s.serie());
        body.put("numero", s.numero());
        body.put("fecha_de_emision", s.fechaEmision().toString());
        body.put("moneda", "PEN");
        body.put("tipo_operacion", "0101");
        // Boleta sin documento: SUNAT acepta DNI 99999999 para montos menores a S/ 700.
        body.put("cliente_tipo_de_documento", sinDocumento ? "1" : s.clienteTipoDocumento());
        body.put("cliente_numero_de_documento", sinDocumento ? "99999999" : s.clienteNumeroDocumento());
        body.put("cliente_denominacion", s.clienteNombre());
        body.put("cliente_direccion", blankToGuion(s.clienteDireccion()));
        body.put("items", List.of(item));
        body.put("total", decimal(s.total(), 2));
        return enviar("/api/v3/documents", body);
    }

    @Override
    public ResultadoEmision anular(boolean factura, String serie, int numero, String motivo) {
        if (factura) {
            return enviar("/api/v3/voided", Map.of(
                    "documento", "comunicacion_baja",
                    "motivo", motivo,
                    "documento_afectado", Map.of("documento", "factura", "serie", serie, "numero", String.valueOf(numero))));
        }
        // Las boletas se anulan en el resumen diario.
        return enviar("/api/v3/daily-summary", Map.of(
                "documento", "resumen_diario",
                "documentos_afectados", List.of(Map.of(
                        "accion_resumen", "anular", "documento", "boleta",
                        "serie", serie, "numero", String.valueOf(numero)))));
    }

    @Override
    public ResultadoEmision consultar(boolean factura, String serie, int numero) {
        return enviar("/api/v3/status", Map.of(
                "documento", factura ? "factura" : "boleta", "serie", serie, "numero", numero));
    }

    @SuppressWarnings("unchecked")
    private ResultadoEmision enviar(String ruta, Map<String, Object> body) {
        Map<String, Object> respuesta;
        try {
            respuesta = http.post()
                    .uri(ruta)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    // Los errores 4xx traen el motivo en el cuerpo: los leemos en vez de lanzar.
                    .onStatus(status -> status.is4xxClientError(), (req, res) -> { })
                    .body(Map.class);
        } catch (RestClientException e) {
            log.warn("APISUNAT no respondió en {}: {}", ruta, e.getMessage());
            throw new FacturacionException("No pudimos comunicarnos con el servicio de facturación. Inténtalo en unos minutos.");
        }
        if (respuesta == null) {
            throw new FacturacionException("El servicio de facturación no devolvió respuesta.");
        }
        if (!Boolean.TRUE.equals(respuesta.get("success"))) {
            throw new FacturacionException("El servicio de facturación rechazó el comprobante: " + mensajeDeError(respuesta));
        }
        Map<String, Object> payload = respuesta.get("payload") instanceof Map<?, ?> p
                ? (Map<String, Object>) p : Map.of();
        String estado = String.valueOf(payload.getOrDefault("estado", "PENDIENTE"));
        Boolean aceptado = switch (estado) {
            case "ACEPTADO" -> true;
            case "RECHAZADO", "ANULADO_POR_SUNAT" -> false;
            default -> null;
        };
        String pdf = null;
        if (payload.get("pdf") instanceof Map<?, ?> enlaces) {
            Object a4 = enlaces.get("a4");
            pdf = a4 != null ? a4.toString() : (enlaces.get("ticket") == null ? null : enlaces.get("ticket").toString());
        }
        String mensaje = respuesta.get("message") == null ? estado : respuesta.get("message").toString();
        return new ResultadoEmision(aceptado, false, mensaje, pdf,
                texto(payload.get("xml")), texto(payload.get("hash")));
    }

    private static String mensajeDeError(Map<String, Object> respuesta) {
        StringBuilder sb = new StringBuilder(String.valueOf(respuesta.getOrDefault("message", "sin detalle")));
        Object payload = respuesta.get("payload");
        if (payload instanceof Map<?, ?> p && p.get("documento") != null) {
            sb.append(" (").append(p.get("documento")).append(")");
        }
        return sb.toString();
    }

    private static String texto(Object o) {
        return o == null ? null : o.toString();
    }

    private static String blankToGuion(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    static String decimal(double valor, int decimales) {
        return BigDecimal.valueOf(valor).setScale(decimales, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
