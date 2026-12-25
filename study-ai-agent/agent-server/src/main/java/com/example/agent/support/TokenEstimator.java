package com.example.agent.support;

/**
 * 轻量 token 估算：只用于预算预检与台账，不用于计费对账（真实用量以厂商返回为准）。
 * 中文约 1 字 ≈ 1 token，英文约 4 字符 ≈ 1 token，这里取折中值 2 字符/token。
 */
public final class TokenEstimator {

    private TokenEstimator() {
    }

    public static int estimate(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(text.length() / 2.0));
    }
}
