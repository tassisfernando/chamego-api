package com.tassisfernando.chamegoapi.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Eager com {@code spring.main.lazy-initialization=true}: o executor do digest
 * e o {@code @EnableAsync} precisam existir antes do primeiro disparo cron/async.
 */
@Configuration
@EnableAsync
@Lazy(false)
public class AsyncConfig {

    @Bean(name = "digestExecutor")
    Executor digestExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(4);
        executor.setThreadNamePrefix("digest-async-");
        executor.initialize();
        return executor;
    }
}