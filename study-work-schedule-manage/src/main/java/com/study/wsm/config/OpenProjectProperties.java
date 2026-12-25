package com.study.wsm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/**
 * OpenProject 底座接入配置：薄层只对接真实 /api/v3 数据源。
 */
@ConfigurationProperties(prefix = "op")
public class OpenProjectProperties {

    private String baseUrl = "";
    private String apiToken = "";
    private int pageSize = 200;
    private boolean syncOnStart = true;
    private int connectTimeoutSeconds = 10;
    private int readTimeoutSeconds = 60;

    /** base-url 是否已配置，未配置时同步会给出明确错误而不是静默空数据 */
    public boolean isConfigured() {
        return StringUtils.hasText(baseUrl);
    }

    public String getApiRoot() {
        String root = baseUrl == null ? "" : baseUrl.trim();
        while (root.endsWith("/")) {
            root = root.substring(0, root.length() - 1);
        }
        return root + "/api/v3";
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiToken() {
        return apiToken;
    }

    public void setApiToken(String apiToken) {
        this.apiToken = apiToken;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public boolean isSyncOnStart() {
        return syncOnStart;
    }

    public void setSyncOnStart(boolean syncOnStart) {
        this.syncOnStart = syncOnStart;
    }

    public int getConnectTimeoutSeconds() {
        return connectTimeoutSeconds;
    }

    public void setConnectTimeoutSeconds(int connectTimeoutSeconds) {
        this.connectTimeoutSeconds = connectTimeoutSeconds;
    }

    public int getReadTimeoutSeconds() {
        return readTimeoutSeconds;
    }

    public void setReadTimeoutSeconds(int readTimeoutSeconds) {
        this.readTimeoutSeconds = readTimeoutSeconds;
    }
}
