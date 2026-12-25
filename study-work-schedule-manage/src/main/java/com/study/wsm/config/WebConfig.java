package com.study.wsm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

/**
 * Web 层配置：跨域（前端页面内嵌在 static，跨域主要用于外部系统对接）。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AppProperties appProperties;

    public WebConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String origins = appProperties.getCorsAllowedOrigins();
        String[] patterns = StringUtils.hasText(origins)
                ? Arrays.stream(origins.split(",")).map(String::trim).filter(StringUtils::hasText).toArray(String[]::new)
                : new String[]{"*"};
        registry.addMapping("/api/**")
                .allowedOriginPatterns(patterns)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
