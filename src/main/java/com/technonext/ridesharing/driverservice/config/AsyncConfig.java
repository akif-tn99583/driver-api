package com.technonext.ridesharing.driverservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public AsyncTaskExecutor taskExecutor() {
        return new VirtualThreadTaskExecutor("driverservice-executor-");
    }

    @Bean("exportWorkerThreadPool")
    public Executor exportWorkerThreadPool() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Core pool size: 5 threads always alive
        executor.setCorePoolSize(5);

        // Max pool size: up to 10 during peak
        executor.setMaxPoolSize(10);

        // Queue capacity: 100 jobs waiting
        executor.setQueueCapacity(100);

        // Thread naming for debugging
        executor.setThreadNamePrefix("export-worker-");

        // Rejection policy: run in caller thread if full
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // Wait for tasks on shutdown
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();
        return executor;
    }
}

