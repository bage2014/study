package com.example.agentclient.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 调用方与 Agent 之间的连接参数：统一配置，便于后续接入配置中心动态调整。
 */
@ConfigurationProperties(prefix = "agent.client")
public class AgentClientProperties {

    /** Agent 服务地址 */
    private String baseUrl = "http://localhost:8080";

    /** 同步调用整体超时 */
    private Duration readTimeout = Duration.ofSeconds(60);

    /** 流式调用整体超时 */
    private Duration streamTimeout = Duration.ofSeconds(300);

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }

    public Duration getStreamTimeout() {
        return streamTimeout;
    }

    public void setStreamTimeout(Duration streamTimeout) {
        this.streamTimeout = streamTimeout;
    }
}
