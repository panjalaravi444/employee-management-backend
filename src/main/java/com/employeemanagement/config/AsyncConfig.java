package com.employeemanagement.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;

/**
 * Configuration for async task execution and thread pools
 * Demonstrates: ExecutorService, Thread Pools (Fixed, Cached, Scheduled)
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * FixedThreadPool for email notifications
     * Fixed number of threads (5) to control resource usage
     */
    @Bean(name = "emailExecutor")
    public Executor emailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("EmailNotification-");
        executor.initialize();
        log.info("Email notification executor initialized with 5 fixed threads");
        return executor;
    }

    /**
     * CachedThreadPool for report generation
     * Creates new threads as needed, reuses idle threads
     */
    @Bean(name = "reportExecutor")
    public Executor reportExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(0);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("ReportGenerator-");
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        log.info("Report generation executor initialized with cached thread pool");
        return executor;
    }

    /**
     * ScheduledExecutorService for scheduled tasks
     * Used for birthday reminders, periodic reports, etc.
     */
    @Bean(name = "scheduledExecutor")
    public ScheduledExecutorService scheduledExecutorService() {
        ScheduledExecutorService executor = Executors.newScheduledThreadPool(3, new ThreadFactory() {
            private int count = 0;

            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r);
                thread.setName("ScheduledTask-" + count++);
                thread.setDaemon(true);
                return thread;
            }
        });
        log.info("Scheduled executor initialized with 3 threads");
        return executor;
    }

    /**
     * Custom ExecutorService for bulk operations
     * Demonstrates manual ExecutorService usage
     */
    @Bean(name = "bulkOperationExecutor")
    public Executor bulkOperationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("BulkOperation-");
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        log.info("Bulk operation executor initialized with 10-20 threads");
        return executor;
    }
}
