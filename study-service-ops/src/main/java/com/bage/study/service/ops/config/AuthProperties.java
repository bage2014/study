package com.bage.study.service.ops.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 登录账号配置，默认保留 admin / Acbd123456。
 */
@ConfigurationProperties(prefix = "study-service-ops.auth")
public class AuthProperties {

    private String username = "admin";

    private String password = "Acbd123456";

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
