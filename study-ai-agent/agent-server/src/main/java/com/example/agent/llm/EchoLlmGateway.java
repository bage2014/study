package com.example.agent.llm;

import com.example.agent.tool.ToolCatalog;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * 离线演示网关：不访问任何模型服务，用于在没有 API Key 的环境跑通
 * "上下文装配 → 运行时 → 落库 → SSE 推送" 全链路。
 * 切换到真实模型：设置 agent.llm.mode=spring-ai。
 */
@Component
@ConditionalOnProperty(name = "agent.llm.mode", havingValue = "echo", matchIfMissing = true)
public class EchoLlmGateway implements LlmGateway {

    private final ToolCatalog toolCatalog;

    public EchoLlmGateway(ToolCatalog toolCatalog) {
        this.toolCatalog = toolCatalog;
    }

    @Override
    public String complete(LlmRequest request) {
        return buildAnswer(request);
    }

    @Override
    public Flux<String> stream(LlmRequest request) {
        List<String> chunks = split(buildAnswer(request), 12);
        return Flux.fromIterable(chunks).delayElements(Duration.ofMillis(30));
    }

    private String buildAnswer(LlmRequest request) {
        String question = request.userPrompt();
        String tools = String.join(", ", toolCatalog.descriptors().stream().map(d -> d.name()).toList());
        return "【echo 模式】当前未接入真实模型，已完整跑通链路。\n"
                + "可用工具: " + (tools.isEmpty() ? "无" : tools) + "\n"
                + "你发送的上下文长度为 " + question.length() + " 字符；"
                + "设置 agent.llm.mode=spring-ai 并提供 API Key 后即可获得真实回答。";
    }

    private List<String> split(String text, int size) {
        List<String> chunks = new ArrayList<>();
        for (int i = 0; i < text.length(); i += size) {
            chunks.add(text.substring(i, Math.min(text.length(), i + size)));
        }
        return chunks;
    }
}
