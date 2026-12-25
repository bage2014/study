package com.example.agent.context;

/**
 * 装配结果。
 *
 * @param systemPrompt    系统指令（稳定内容，放在最前面以提升提示词缓存命中率）
 * @param userPrompt      用户侧上下文 + 当前问题
 * @param estimatedTokens 发送前的 token 估算，用于预算预检
 * @param historyMessages 实际纳入的历史消息条数
 */
public record AssembledContext(String systemPrompt, String userPrompt, int estimatedTokens, int historyMessages) {

    public String summary() {
        return "promptChars=" + (systemPrompt.length() + userPrompt.length())
                + ", estimatedTokens=" + estimatedTokens
                + ", historyMessages=" + historyMessages;
    }
}
