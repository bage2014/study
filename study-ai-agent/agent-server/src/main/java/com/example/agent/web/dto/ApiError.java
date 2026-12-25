package com.example.agent.web.dto;

/**
 * 统一错误响应。
 *
 * @param code    错误码：VALIDATION_ERROR / BUDGET_EXCEEDED / MODEL_ERROR / RUN_NOT_FOUND / INTERNAL_ERROR
 * @param message 错误说明
 */
public record ApiError(String code, String message) {
}
