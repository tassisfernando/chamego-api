package com.tassisfernando.chamegoapi.infrastructure.config;

import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Após a porta HTTP abrir, aquece o JPA em background (não bloqueia o health do Render).
 * Usa {@link ObjectProvider} para não forçar o EntityManagerFactory no construtor eager.
 */
@Component
@Lazy(false)
public class StartupWarmup {

    private static final Logger LOG = LoggerFactory.getLogger(StartupWarmup.class);

    private final ObjectProvider<EntityManagerFactory> entityManagerFactory;

    public StartupWarmup(ObjectProvider<EntityManagerFactory> entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Async("digestExecutor")
    @EventListener(ApplicationReadyEvent.class)
    public void aquecerAposPronto() {
        try {
            EntityManagerFactory emf = entityManagerFactory.getIfAvailable();
            if (emf == null) {
                return;
            }
            emf.createEntityManager().close();
            LOG.info("Warmup pós-boot: EntityManagerFactory pronto.");
        } catch (RuntimeException ex) {
            LOG.warn("Warmup pós-boot ignorado: {}", ex.getMessage());
        }
    }
}