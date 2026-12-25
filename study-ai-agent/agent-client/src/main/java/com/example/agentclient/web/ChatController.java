package com.example.agentclient.web;

import com.example.agentclient.service.AgentGateway;
import com.example.agentclient.web.dto.AgentChatResponse;
import com.example.agentclient.web.dto.ClientChatRequest;
import com.example.agentclient.web.dto.ToolInfo;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 业务侧对接入口：把 Agent 的同步与流式能力暴露给前端/其他服务。
 */
@RestController
@RequestMapping("/api/v1")
public class ChatController {

    private final AgentGateway agentGateway;

    public ChatController(AgentGateway agentGateway) {
        this.agentGateway = agentGateway;
    }

    @PostMapping("/chat")
    public Mono<AgentChatResponse> chat(@Valid @RequestBody ClientChatRequest request) {
        return agentGateway.chat(request);
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatStream(@Valid @RequestBody ClientChatRequest request) {
        return agentGateway.stream(request);
    }

    @GetMapping("/tools")
    public Mono<List<ToolInfo>> tools() {
        return agentGateway.tools();
    }
}
