package com.example.intranet_school.infrastructure.config;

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

    @Bean
    public ProveedorFacturacion proveedorFacturacion(
            @Value("${app.facturacion.proveedor:simulado}") String proveedor,
            @Value("${app.facturacion.apisunat.token:}") String token,
            @Value("${app.facturacion.apisunat.entorno:sandbox}") String entorno,
            @Value("${app.demo.enabled:false}") boolean demo) {
        return elegir(proveedor, token, entorno, demo, RestClient.builder());
    }

    static ProveedorFacturacion elegir(String proveedor, String token, String entorno, boolean demo,
                                       RestClient.Builder builder) {
        String p = proveedor == null ? "" : proveedor.trim().toLowerCase(Locale.ROOT);
        if (demo) {
            if (!p.isEmpty() && !"simulado".equals(p)) {
                log.warn("La demo está activa: se ignora el proveedor '{}' y la facturación queda simulada.", p);
            }
            return new ProveedorSimulado();
        }
        if ("apisunat".equals(p)) {
            if (token == null || token.isBlank()) {
                throw new IllegalStateException("Falta APISUNAT_TOKEN para usar APISUNAT como proveedor de facturación.");
            }
            boolean produccion = "produccion".equalsIgnoreCase(entorno == null ? "" : entorno.trim());
            log.info("Facturación con APISUNAT en entorno {}", produccion ? "de producción" : "de pruebas");
            return new ProveedorApisunat(builder,
                    produccion ? ProveedorApisunat.URL_PRODUCCION : ProveedorApisunat.URL_SANDBOX, token.trim());
        }
        if (!p.isEmpty() && !"simulado".equals(p)) {
            throw new IllegalStateException("Proveedor de facturación desconocido: " + proveedor + " (usa simulado o apisunat).");
        }
        return new ProveedorSimulado();
    }
}
