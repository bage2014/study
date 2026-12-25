package com.example.cidi.web;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 返回当前实例的版本与环境信息，用于验证蓝绿/灰度时请求落到了哪个槽。
 */
@RestController
public class VersionController {

    private final Environment environment;

    public VersionController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/api/version")
    public Map<String, Object> version() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("app", environment.getProperty("spring.application.name", "order-api"));
        info.put("release", environment.getProperty("RELEASE_VERSION", "dev"));
        info.put("env", environment.getProperty("APP_ENV", "local"));
        info.put("host", System.getenv().getOrDefault("HOSTNAME", "unknown"));
        info.put("time", OffsetDateTime.now().toString());
        return info;
    }
}
