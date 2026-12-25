package com.example.agentclient.service;

import com.example.agentclient.config.AgentClientProperties;
import com.example.agentclient.web.dto.AgentChatResponse;
import com.example.agentclient.web.dto.ApiError;
import com.example.agentclient.web.dto.ClientChatRequest;
import com.example.agentclient.web.dto.ToolInfo;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Agent 访问层：同步、流式、工具清单三个能力，统一超时与错误映射。
 */
@Service
public class AgentGateway {

    private static final ParameterizedTypeReference<List<ToolInfo>> TOOL_LIST =
            new ParameterizedTypeReference<>() {
            };

    private static final ParameterizedTypeReference<ServerSentEvent<String>> SSE_EVENT =
            new ParameterizedTypeReference<>() {
            };

    private final WebClient webClient;
    private final AgentClientProperties properties;

    public AgentGateway(WebClient agentWebClient, AgentClientProperties properties) {
        this.webClient = agentWebClient;
        this.properties = properties;
    }

    public Mono<AgentChatResponse> chat(ClientChatRequest request) {
        return webClient.post()
                .uri("/api/v1/agent/runs")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::toException)
                .bodyToMono(AgentChatResponse.class)
                .timeout(properties.getReadTimeout());
    }

    public Flux<ServerSentEvent<String>> stream(ClientChatRequest request) {
        return webClient.post()
                .uri("/api/v1/agent/runs/stream")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::toException)
                .bodyToFlux(SSE_EVENT)
                .timeout(properties.getStreamTimeout());
    }

    public Mono<List<ToolInfo>> tools() {
        return webClient.get()
                .uri("/api/v1/agent/tools")
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::toException)
                .bodyToMono(TOOL_LIST)
                .timeout(properties.getReadTimeout());
    }

    private Mono<? extends Throwable> toException(ClientResponse response) {
        return response.bodyToMono(ApiError.class)
                .map(AgentCallException::from)
                .defaultIfEmpty(new AgentCallException("AGENT_HTTP_" + response.statusCode().value(),
                        "Agent 返回错误状态：" + response.statusCode()));
    }
}
