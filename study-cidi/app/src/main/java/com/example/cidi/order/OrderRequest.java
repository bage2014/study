package com.example.cidi.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 创建订单入参。校验失败由 Spring 统一返回 400，用于验证流水线与灰度链路。
 */
public record OrderRequest(
        @NotBlank(message = "title 不能为空")
        @Size(max = 64, message = "title 长度不能超过 64")
        String title) {
}
