package com.example.agent.context;

import com.example.agent.config.AgentProperties;
import com.example.agent.memory.ConversationMemory;
import com.example.agent.memory.MemoryMessage;
import com.example.agent.runtime.AgentCommand;
import com.example.agent.support.TokenEstimator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/**
 * 默认上下文装配：按"指令 → 历史 → 当前问题"顺序拼装，并对历史做 token 预算裁剪。
 * v0.1 未接入检索（RAG），预留 retrieval 槽位，见技术方案 §5.3。
 */
@Component
public class DefaultContextAssembler implements ContextAssembler {

    private final ConversationMemory memory;
    private final AgentProperties properties;
    private final String systemPrompt;

    public DefaultContextAssembler(ConversationMemory memory,
                                   AgentProperties properties,
                                   @Value("${agent.prompt.system-location:classpath:prompts/system.md}") Resource systemPromptResource)
            throws IOException {
        this.memory = memory;
        this.properties = properties;
        this.systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
    }

    @Override
    public AssembledContext assemble(AgentCommand command) {
        int historyBudget = (int) (properties.getBudget().getMaxInputTokens()
                * properties.getContext().getHistoryRatio());

        List<MemoryMessage> recent = memory.recent(command.conversationId(), properties.getMemory().getMaxMessages());
        List<MemoryMessage> selected = trimFromNewest(recent, historyBudget);

        StringBuilder userPrompt = new StringBuilder();
        if (!selected.isEmpty()) {
            userPrompt.append("[历史对话]\n");
            for (MemoryMessage message : selected) {
                userPrompt.append("user".equals(message.role()) ? "用户: " : "助手: ")
                        .append(message.content())
                        .append('\n');
            }
            userPrompt.append('\n');
        }
        userPrompt.append("[当前问题]\n").append(command.message());

        String userText = userPrompt.toString();
        int estimated = TokenEstimator.estimate(systemPrompt) + TokenEstimator.estimate(userText);
        return new AssembledContext(systemPrompt, userText, estimated, selected.size());
    }

    private List<MemoryMessage> trimFromNewest(List<MemoryMessage> messages, int budget) {
        List<MemoryMessage> selected = new ArrayList<>();
        int used = 0;
        for (int i = messages.size() - 1; i >= 0; i--) {
            MemoryMessage message = messages.get(i);
            int cost = TokenEstimator.estimate(message.content());
            if (used + cost > budget) {
                break;
            }
            used += cost;
            selected.add(message);
        }
        Collections.reverse(selected);
        return selected;
    }
}
