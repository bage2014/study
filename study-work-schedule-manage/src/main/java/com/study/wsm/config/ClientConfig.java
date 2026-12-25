package com.study.wsm.config;

import com.study.wsm.client.HttpOpenProjectClient;
import com.study.wsm.client.OpenProjectClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 数据源装配：薄层只对接真实 OpenProject /api/v3。
 */
@Configuration
public class ClientConfig {

    @Bean
    public OpenProjectClient openProjectClient(OpenProjectProperties properties) {
        return new HttpOpenProjectClient(properties);
    }
}
