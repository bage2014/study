package com.example.agent.web;

import com.example.agent.config.AgentProperties;
import com.example.agent.runtime.AgentCommand;
import com.example.agent.runtime.AgentRuntime;
import com.example.agent.runtime.AgentStreamEvent;
import com.example.agent.tool.ToolCatalog;
import com.example.agent.web.dto.ChatRequest;
import com.example.agent.web.dto.ChatResponse;
import com.example.agent.web.dto.ToolView;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Agent 对外接口：同步 + 流式（SSE）。
 * 事件约定：started(runId) → delta(文本增量)* → completed(ChatResponse) / failed({runId,code,message})
 */
@RestController
@RequestMapping("/api/v1/agent")
public class AgentController {

    private static final Logger log = LoggerFactory.getLogger(AgentController.class);

    private final AgentRuntime runtime;
    private final ToolCatalog toolCatalog;
    private final AgentProperties properties;

    public AgentController(AgentRuntime runtime, ToolCatalog toolCatalog, AgentProperties properties) {
        this.runtime = runtime;
        this.toolCatalog = toolCatalog;
        this.properties = properties;
    }

    @PostMapping("/runs")
    public ChatResponse run(@Valid @RequestBody ChatRequest request) {
        return ChatResponse.from(runtime.run(toCommand(request)));
    }

    @GetMapping("/runs/{runId}")
    public ChatResponse find(@PathVariable String runId) {
        return ChatResponse.from(runtime.find(runId));
    }

    @PostMapping(value = "/runs/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@Valid @RequestBody ChatRequest request) {
        SseEmitter emitter = new SseEmitter(properties.getStream().getTimeout().toMillis());
        runtime.stream(toCommand(request)).subscribe(
                event -> send(emitter, event),
                error -> {
                    log.warn("SSE 推送异常", error);
                    emitter.completeWithError(error);
                },
                emitter::complete);
        return emitter;
    }

    @GetMapping("/tools")
    public List<ToolView> tools() {
        return toolCatalog.descriptors().stream()
                .map(descriptor -> new ToolView(descriptor.name(), descriptor.description()))
                .toList();
    }

    private void send(SseEmitter emitter, AgentStreamEvent event) {
        try {
            switch (event) {
                case AgentStreamEvent.Started started -> emitter.send(
                        SseEmitter.event().name("started").data(started.runId()));
                case AgentStreamEvent.Delta delta -> emitter.send(
                        SseEmitter.event().name("delta").data(delta.text()));
                case AgentStreamEvent.Completed completed -> {
                    emitter.send(SseEmitter.event().name("completed")
                            .data(ChatResponse.from(completed.result()), MediaType.APPLICATION_JSON));
                    emitter.complete();
                }
                case AgentStreamEvent.Failed failed -> {
                    emitter.send(SseEmitter.event().name("failed")
                            .data(Map.of("runId", failed.runId(),
                                    "code", failed.code(),
                                    "message", String.valueOf(failed.message())),
                                    MediaType.APPLICATION_JSON));
                    emitter.complete();
                }
            }
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
    }

    private AgentCommand toCommand(ChatRequest request) {
        return new AgentCommand(request.conversationId(), request.message(), request.tenantId(), request.userId());
    }
}
