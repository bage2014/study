package com.example.agent.llm;

import reactor.core.publisher.Flux;

/**
 * 模型网关：把"模型调用"收敛为一个接口，便于切换厂商、降级、Mock 与单元测试。
 */
public interface LlmGateway {

    String complete(LlmRequest request);

    Flux<String> stream(LlmRequest request);
}
