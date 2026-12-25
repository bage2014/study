package com.example.cidi.release.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class TaskExecutorConfig {

    @Bean(name = "releaseTaskExecutor")
    public ThreadPoolTaskExecutor releaseTaskExecutor(ReleaseConfig config) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(config.getTaskThreadCount());
        executor.setMaxPoolSize(config.getTaskThreadCount());
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("release-task-");
        // 队列满时直接拒绝，避免任务被静默丢弃后前端一直排队
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }
}
