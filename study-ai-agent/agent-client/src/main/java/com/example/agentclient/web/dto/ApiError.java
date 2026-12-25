package com.example.agentclient.web.dto;

/**
 * 统一错误响应。
 */
public record ApiError(String code, String message) {
}
