package Shortner.UrlShortner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

/**
 * Configuration class enabling asynchronous task execution in Spring.
 * Registers a customized thread pool specifically for processing analytics tasks.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Exposes a ThreadPoolTaskExecutor bean.
     * Core pool size is kept at 10 threads, scaling up to a max of 50 threads.
     * Keeps up to 500 tasks in the queue before scaling up or rejecting.
     */
    @Bean(name = "analyticsTaskExecutor")
    public Executor analyticsTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("AnalyticsExecutor-");
        executor.initialize();
        return executor;
    }
}
