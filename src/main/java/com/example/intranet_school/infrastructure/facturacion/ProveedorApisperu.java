package com.example.intranet_school.infrastructure.facturacion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Emisión por APIsPeru. Cada colegio es una "empresa" en su panel, con su propio token y su
 * entorno (beta o producción): el entorno lo decide la empresa, no esta clase. APIsPeru pide en
 * cada comprobante los datos del emisor y los totales calculados (formato de la librería Greenter).
 */
@Slf4j
public class ProveedorApisperu implements ProveedorFacturacion {

    public static final String URL = "https://facturacion.apisperu.com/api/v1";

    private final RestClient http;
    private final Emisor emisor;

    public ProveedorApisperu(RestClient.Builder builder, String baseUrl, String token, Emisor emisor) {
        this.http = builder.baseUrl(baseUrl).defaultHeader("Authorization", "Bearer " + token).build();
        this.emisor = emisor;
    }

    @Override
    public String nombre() {
        return "APISPERU";
    }

    @Override
    public ResultadoEmision emitir(SolicitudComprobante s) {
        AfectacionIgv af = s.afectacion();
        double total = AfectacionIgv.redondear(s.total());
        double igv = af.igvDe(total);
        double valor = AfectacionIgv.redondear(total - igv);

        Map<String, Object> detalle = new LinkedHashMap<>();
        detalle.put("codProducto", "SERV");
        detalle.put("unidad", "ZZ"); // servicio
        detalle.put("descripcion", s.descripcion());
        detalle.put("cantidad", 1);
        detalle.put("mtoValorUnitario", dec(valor));
        detalle.put("mtoValorVenta", dec(valor));
        detalle.put("mtoBaseIgv", dec(valor));
        detalle.put("porcentajeIgv", af.porcentaje);
        detalle.put("igv", dec(igv));
        detalle.put("tipAfeIgv", af.codigoSunat);
        detalle.put("totalImpuestos", dec(igv));
        detalle.put("mtoPrecioUnitario", dec(total));

        boolean sinDocumento = "-".equals(s.clienteTipoDocumento());
        Map<String, Object> cliente = new LinkedHashMap<>();
        // Boleta sin documento: SUNAT acepta "clientes varios" para montos menores a S/ 700.
        cliente.put("tipoDoc", sinDocumento ? "1" : s.clienteTipoDocumento());
        cliente.put("numDoc", sinDocumento ? "99999999" : s.clienteNumeroDocumento());
        cliente.put("rznSocial", s.clienteNombre());
        if (s.clienteDireccion() != null && !s.clienteDireccion().isBlank()) {
            cliente.put("address", Map.of("direccion", s.clienteDireccion()));
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ublVersion", "2.1");
        body.put("tipoOperacion", "0101");
        body.put("tipoDoc", s.factura() ? "01" : "03");
        body.put("serie", s.serie());
        body.put("correlativo", String.valueOf(s.numero()));
        body.put("fechaEmision", fecha(s.fechaEmision()));
        body.put("formaPago", Map.of("moneda", "PEN", "tipo", "Contado"));
        body.put("tipoMoneda", "PEN");
        body.put("client", cliente);
        body.put("company", company());
        switch (af) {
            case GRAVADO -> body.put("mtoOperGravadas", dec(valor));
            case EXONERADO -> body.put("mtoOperExoneradas", dec(valor));
            case INAFECTO -> body.put("mtoOperInafectas", dec(valor));
        }
        body.put("mtoIGV", dec(igv));
        body.put("totalImpuestos", dec(igv));
        body.put("valorVenta", dec(valor));
        body.put("subTotal", dec(total));
        body.put("mtoImpVenta", dec(total));
        body.put("details", List.of(detalle));
        body.put("legends", List.of(Map.of("code", "1000", "value", MontoEnLetras.soles(total))));

        Map<String, Object> r = enviar("/invoice/send", body);
        Map<?, ?> sunat = mapa(r.get("sunatResponse"));
        if (sunat == null) {
            return new ResultadoEmision(null, false, "Enviado; SUNAT aún no responde.", null, null, texto(r.get("hash")));
        }
        if (!Boolean.TRUE.equals(sunat.get("success"))) {
            Map<?, ?> error = mapa(sunat.get("error"));
            String msg = error == null ? "SUNAT no aceptó el comprobante." : error.get("code") + " - " + error.get("message");
            return new ResultadoEmision(false, false, msg, null, null, texto(r.get("hash")));
        }
        Map<?, ?> cdr = mapa(sunat.get("cdrResponse"));
        String codigo = cdr == null ? "0" : String.valueOf(cdr.get("code"));
        String descripcion = cdr == null ? "Aceptado" : String.valueOf(cdr.get("description"));
        // Código 0: aceptado. Del 4000 en adelante son observaciones: el comprobante es válido igual.
        boolean aceptado = "0".equals(codigo) || codigo.length() == 4 && codigo.compareTo("4000") >= 0;
        return new ResultadoEmision(aceptado, false, descripcion, null, null, texto(r.get("hash")));
    }

    @Override
    public ResultadoEmision anular(boolean factura, String serie, int numero, String motivo) {
        LocalDate hoy = LocalDate.now(java.time.ZoneId.of("America/Lima"));
        String correlativo = String.valueOf(numero % 100000);
        Map<String, Object> body = new LinkedHashMap<>();
        String ruta;
        if (factura) {
            ruta = "/voided/send";
            body.put("correlativo", correlativo);
            body.put("fecGeneracion", fecha(hoy));
            body.put("fecComunicacion", fecha(hoy));
            body.put("company", company());
            body.put("details", List.of(Map.of("tipoDoc", "01", "serie", serie,
                    "correlativo", String.valueOf(numero), "desMotivoBaja", motivo)));
        } else {
            // Las boletas se anulan con un resumen diario, estado 3 = anulación.
            ruta = "/summary/send";
            body.put("correlativo", correlativo);
            body.put("fecGeneracion", fecha(hoy));
            body.put("fecResumen", fecha(hoy));
            body.put("moneda", "PEN");
            body.put("company", company());
            body.put("details", List.of(Map.of("tipoDoc", "03", "serieNro", serie + "-" + numero, "estado", "3")));
        }
        Map<String, Object> r = enviar(ruta, body);
        Map<?, ?> sunat = mapa(r.get("sunatResponse"));
        if (sunat != null && !Boolean.TRUE.equals(sunat.get("success"))) {
            Map<?, ?> error = mapa(sunat.get("error"));
            return new ResultadoEmision(false, false, error == null ? "SUNAT no aceptó la anulación." : String.valueOf(error.get("message")),
                    null, null, null);
        }
        String ticket = sunat == null ? null : texto(sunat.get("ticket"));
        return new ResultadoEmision(null, false, ticket == null ? "Anulación enviada." : "Anulación enviada, ticket " + ticket + ".",
                null, null, null);
    }

    @Override
    public ResultadoEmision consultar(boolean factura, String serie, int numero) {
        // APIsPeru responde la emisión al momento; si quedó pendiente, se revisa en su panel.
        throw new FacturacionException("APIsPeru no permite consultar el estado desde la intranet. Revísalo en el panel de APIsPeru.");
    }

    private Map<String, Object> company() {
        Map<String, Object> address = new LinkedHashMap<>();
        address.put("direccion", emisor.direccion());
        address.put("ubigueo", emisor.ubigeo());
        address.put("departamento", emisor.departamento());
        address.put("provincia", emisor.provincia());
        address.put("distrito", emisor.distrito());
        address.put("codLocal", "0000");
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("ruc", emisor.ruc());
        c.put("razonSocial", emisor.razonSocial());
        c.put("nombreComercial", emisor.nombreComercial() == null || emisor.nombreComercial().isBlank()
                ? emisor.razonSocial() : emisor.nombreComercial());
        c.put("address", address);
        return c;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> enviar(String ruta, Map<String, Object> body) {
        Map<String, Object> r;
        try {
            r = http.post().uri(ruta).contentType(MediaType.APPLICATION_JSON).body(body).retrieve()
                    .onStatus(st -> st.is4xxClientError(), (req, res) -> {
                        if (res.getStatusCode().value() == 401) {
                            throw new FacturacionException("APIsPeru rechazó el token. Revisa APISPERU_TOKEN en Railway.");
                        }
                    })
                    .body(Map.class);
        } catch (FacturacionException e) {
            throw e;
        } catch (RestClientException e) {
            log.warn("APIsPeru no respondió en {}: {}", ruta, e.getMessage());
            throw new FacturacionException("No pudimos comunicarnos con el servicio de facturación. Inténtalo en unos minutos.");
        }
        if (r == null) throw new FacturacionException("El servicio de facturación no devolvió respuesta.");
        if (r.get("message") != null && r.get("sunatResponse") == null && r.get("hash") == null) {
            throw new FacturacionException("El servicio de facturación rechazó el comprobante: " + r.get("message"));
        }
        return r;
    }

    private static Map<?, ?> mapa(Object o) {
        return o instanceof Map<?, ?> m ? m : null;
    }

    private static String texto(Object o) {
        return o == null ? null : o.toString();
    }

    static String fecha(LocalDate d) {
        return d + "T00:00:00-05:00";
    }

    static BigDecimal dec(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
    }
}
