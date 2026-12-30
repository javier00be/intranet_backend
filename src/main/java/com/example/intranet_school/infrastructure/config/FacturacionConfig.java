package com.example.intranet_school.infrastructure.config;

import com.example.intranet_school.infrastructure.facturacion.Emisor;
import com.example.intranet_school.infrastructure.facturacion.ProveedorApisperu;
import com.example.intranet_school.infrastructure.facturacion.ProveedorApisunat;
import com.example.intranet_school.infrastructure.facturacion.ProveedorFacturacion;
import com.example.intranet_school.infrastructure.facturacion.ProveedorSimulado;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.Locale;

/**
 * Elige con qué servicio se emiten las boletas y facturas. Cada copia de la intranet usa sus
 * propias variables de entorno; sin ellas, o con la demo activa, la emisión es simulada.
 */
@Slf4j
@Configuration
public class FacturacionConfig {

    /** Datos de un proveedor tal como llegan de las variables de entorno. */
    record Ajustes(String proveedor, String tokenApisunat, String entornoApisunat, String tokenApisperu, Emisor emisor) { }

    @Bean
    public ProveedorFacturacion proveedorFacturacion(
            @Value("${app.facturacion.proveedor:simulado}") String proveedor,
            @Value("${app.facturacion.apisunat.token:}") String tokenApisunat,
            @Value("${app.facturacion.apisunat.entorno:sandbox}") String entornoApisunat,
            @Value("${app.facturacion.apisperu.token:}") String tokenApisperu,
            @Value("${app.facturacion.emisor.ruc:}") String ruc,
            @Value("${app.facturacion.emisor.razon-social:}") String razonSocial,
            @Value("${app.facturacion.emisor.nombre-comercial:}") String nombreComercial,
            @Value("${app.facturacion.emisor.direccion:}") String direccion,
            @Value("${app.facturacion.emisor.ubigeo:}") String ubigeo,
            @Value("${app.facturacion.emisor.departamento:}") String departamento,
            @Value("${app.facturacion.emisor.provincia:}") String provincia,
            @Value("${app.facturacion.emisor.distrito:}") String distrito,
            @Value("${app.demo.enabled:false}") boolean demo) {
        Emisor emisor = new Emisor(ruc, razonSocial, nombreComercial, direccion, ubigeo, departamento, provincia, distrito);
        return elegir(new Ajustes(proveedor, tokenApisunat, entornoApisunat, tokenApisperu, emisor), demo, RestClient.builder());
    }

    static ProveedorFacturacion elegir(Ajustes a, boolean demo, RestClient.Builder builder) {
        String p = a.proveedor() == null ? "" : a.proveedor().trim().toLowerCase(Locale.ROOT);
        if (demo) {
            if (!p.isEmpty() && !"simulado".equals(p)) {
                log.warn("La demo está activa: se ignora el proveedor '{}' y la facturación queda simulada.", p);
            }
            return new ProveedorSimulado();
        }
        switch (p) {
            case "", "simulado" -> {
                return new ProveedorSimulado();
            }
            case "apisunat", "lucode" -> {
                String token = requerido(a.tokenApisunat(), "APISUNAT_TOKEN", "APISUNAT (Lucode)");
                boolean produccion = "produccion".equalsIgnoreCase(a.entornoApisunat() == null ? "" : a.entornoApisunat().trim());
                log.info("Facturación con APISUNAT (Lucode) en entorno {}", produccion ? "de producción" : "de pruebas");
                return new ProveedorApisunat(builder,
                        produccion ? ProveedorApisunat.URL_PRODUCCION : ProveedorApisunat.URL_SANDBOX, token);
            }
            case "apisperu" -> {
                String token = requerido(a.tokenApisperu(), "APISPERU_TOKEN", "APIsPeru");
                Emisor e = a.emisor();
                requerido(e.ruc(), "FACTURACION_RUC", "APIsPeru");
                if (!e.ruc().trim().matches("(10|15|17|20)\\d{9}")) {
                    throw new IllegalStateException("FACTURACION_RUC no es un RUC válido de 11 dígitos.");
                }
                requerido(e.razonSocial(), "FACTURACION_RAZON_SOCIAL", "APIsPeru");
                requerido(e.direccion(), "FACTURACION_DIRECCION", "APIsPeru");
                requerido(e.ubigeo(), "FACTURACION_UBIGEO", "APIsPeru");
                log.info("Facturación con APIsPeru (el entorno beta o producción lo define la empresa en su panel)");
                return new ProveedorApisperu(builder, ProveedorApisperu.URL, token,
                        new Emisor(e.ruc().trim(), e.razonSocial().trim(), e.nombreComercial(), e.direccion().trim(),
                                e.ubigeo().trim(), e.departamento(), e.provincia(), e.distrito()));
            }
            default -> throw new IllegalStateException(
                    "Proveedor de facturación desconocido: " + a.proveedor() + " (usa simulado, lucode o apisperu).");
        }
    }

    private static String requerido(String valor, String variable, String proveedor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta " + variable + " para emitir con " + proveedor + ".");
        }
        return valor.trim();
    }
}
