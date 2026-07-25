package com.wateedunexus.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Backs the best-effort geolocation lookup (see GeoLocationService) — a small, bounded pool so
 * a burst of logins can never spawn unbounded background threads or exhaust resources; it's a
 * non-essential enrichment step, not something worth over-provisioning for. Also turns on
 * @Scheduled support, used by the auto-backup job (see BackupScheduleRunner).
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {

    @Bean("auditExecutor")
    public Executor auditExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(3);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("audit-geo-");
        executor.initialize();
        return executor;
    }
}
