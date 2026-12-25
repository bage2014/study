package com.example.agent.llm;

import com.example.agent.config.AgentProperties;
import com.example.agent.tool.ToolCatalog;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * 真实模型网关：Delegate 给 Spring AI ChatClient。
 * 工具调用循环由框架的 ToolCallingAdvisor 负责，这里只负责"给上下文 + 给工具"。
 */
@Component
@ConditionalOnProperty(name = "agent.llm.mode", havingValue = "spring-ai")
public class SpringAiLlmGateway implements LlmGateway {

    private final ChatClient chatClient;
    private final ToolCatalog toolCatalog;
    private final AgentProperties properties;

    public SpringAiLlmGateway(ChatClient.Builder chatClientBuilder,
                              ToolCatalog toolCatalog,
                              AgentProperties properties) {
        this.chatClient = chatClientBuilder.build();
        this.toolCatalog = toolCatalog;
        this.properties = properties;
    }

    @Override
    public String complete(LlmRequest request) {
        var spec = chatClient.prompt()
                .system(request.systemPrompt())
                .user(request.userPrompt());
        List<Object> tools = toolCatalog.toolObjects(properties.getTool().getMaxExposed());
        if (!tools.isEmpty()) {
            spec = spec.tools(tools.toArray());
        }
        return spec.call().content();
    }

    @Override
    public Flux<String> stream(LlmRequest request) {
        var spec = chatClient.prompt()
                .system(request.systemPrompt())
                .user(request.userPrompt());
        List<Object> tools = toolCatalog.toolObjects(properties.getTool().getMaxExposed());
        if (!tools.isEmpty()) {
            spec = spec.tools(tools.toArray());
        }
        return spec.stream().content();
    }
}
