package com.example.agentclient.service;

import com.example.agentclient.web.dto.ApiError;

/**
 * 调用 Agent 失败的统一异常：保留 Agent 侧错误码，便于调用方按码处理。
 */
public class AgentCallException extends RuntimeException {

    private final String code;

    public AgentCallException(String code, String message) {
        super(message);
        this.code = code;
    }

    public AgentCallException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static AgentCallException from(ApiError error) {
        return new AgentCallException(error.code(), error.message());
    }
}
