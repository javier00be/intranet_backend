package com.example.intranet_school.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;

/**
 * Solo en la demo pública (APP_DEMO=true): vuelve a cargar los datos de ejemplo cada noche,
 * para que lo que cambien los visitantes no se acumule. Nunca se activa en la copia de un colegio real.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DemoResetService {

    private final DataSource dataSource;

    @Value("${app.demo.reset-script:data-sample.sql}")
    private String script;

    @Scheduled(cron = "${app.demo.reset-cron:0 0 3 * * *}", zone = "America/Lima")
    public void reiniciarDatos() {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource(script));
        populator.setSqlScriptEncoding(StandardCharsets.UTF_8.name());
        populator.execute(dataSource);
        log.info("Demo: datos de ejemplo cargados de nuevo desde {}", script);
    }
}
