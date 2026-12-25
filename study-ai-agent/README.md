# study-ai-agent

基于 **Java 21 + Spring Boot 4.2 + Spring AI 2.1** 的自研 Agent 学习/演示工程，包含两个独立项目：

| 项目 | 端口 | 说明 |
| --- | --- | --- |
| [agent-server](agent-server) | 8080 | Agent 本体：运行时状态机、上下文装配、工具、记忆、轨迹落库、同步/SSE 接口 |
| [agent-client](agent-client) | 8081 | Agent 调用方：WebClient 转发同步与流式接口，附浏览器测试台 |

设计思路：**模型接入与工具循环用框架（Spring AI），跨请求状态与护栏自己写**。详见 [docs/自研Agent技术方案.md](docs/自研Agent技术方案.md)。

## 1. 快速开始

前置：JDK 21、Maven 3.9+。

```bash
# 终端 1：启动 Agent（默认 echo 模式，不需要任何 API Key）
cd agent-server
mvn spring-boot:run

# 终端 2：启动调用方
cd agent-client
mvn spring-boot:run
```

浏览器打开 <http://localhost:8081/index.html>，输入消息后点「同步调用」或「流式调用（SSE）」。

接入真实模型（OpenAI 协议兼容，DeepSeek / 通义 / 豆包均可）：

```bash
# PowerShell
$env:AGENT_LLM_MODE="spring-ai"
$env:OPENAI_API_KEY="sk-xxxx"
$env:OPENAI_BASE_URL="https://api.deepseek.com"
```

> 模型名等协议参数请按所用 Spring AI 版本的 `spring.ai.openai.*` 键补充，见 [docs/使用与运维.md](docs/使用与运维.md#3-接入真实模型)。

## 2. 技术栈

| 组件 | 版本 | 用途 |
| --- | --- | --- |
| JDK | 21 | 虚拟线程用于工具超时执行 |
| Spring Boot | 4.2.1 | Web / 校验 / Actuator / JDBC |
| Spring AI | 2.1.1（BOM 管理） | ChatClient、@Tool、ToolCallingAdvisor、流式 |
| H2 | 运行时依赖 | 内存库存 run / step（演示用） |
| WebClient | 随 webflux starter | 调用方的 HTTP/SSE 客户端 |

## 3. 目录结构

```
study-ai-agent/
├── README.md
├── docs/
│   ├── 自研Agent技术方案.md      # 选型、核心要点、坑清单、ADR
│   ├── 架构设计.md               # 分层、类职责、状态机、数据模型、扩展点
│   ├── 接口契约与交互.md          # API 字段全表 + JSON 示例 + SSE 时序 + 错误码
│   └── 使用与运维.md             # 启动、配置全表、验证命令、排错
├── agent-server/
│   └── src/main/java/com/example/agent/
│       ├── config/       AgentProperties（全部可调参数）
│       ├── runtime/      运行时：状态机、护栏、落库、流式事件
│       ├── context/      上下文装配与预算裁剪
│       ├── memory/       会话短期记忆
│       ├── llm/          LlmGateway：Spring AI 实现 + Echo 离线实现
│       ├── tool/         工具注册、审计切面、内置工具
│       └── web/          REST / SSE 接口、统一异常
└── agent-client/
    └── src/main/java/com/example/agentclient/
        ├── config/       AgentClientProperties、WebClient
        ├── service/      AgentGateway（同步/流式/工具清单）
        ├── web/          REST 接口与异常处理
        └── resources/static/index.html  浏览器测试台
```

## 4. 接口一览

| 归属 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| Agent | POST | `/api/v1/agent/runs` | 同步执行，返回回答 + 轨迹 |
| Agent | POST | `/api/v1/agent/runs/stream` | SSE 流式执行 |
| Agent | GET | `/api/v1/agent/runs/{runId}` | 查询某次运行及轨迹 |
| Agent | GET | `/api/v1/agent/tools` | 工具清单 |
| 调用方 | POST | `/api/v1/chat` | 转发同步调用 |
| 调用方 | POST | `/api/v1/chat/stream` | 转发 SSE |
| 调用方 | GET | `/api/v1/tools` | 转发工具清单 |

完整字段、示例与错误码见 [docs/接口契约与交互.md](docs/接口契约与交互.md)。

## 5. 已实现 / 未实现

**已实现**：状态机（RUNNING/DONE/FAILED/ABORTED）、时长与 token 护栏、上下文按预算裁剪、会话短期记忆、工具超时/审计/异常降级、run 与 step 落库、同步 + SSE、离线 echo 模式、调用方同步/流式转发。

**未实现（按优先级）**：HITL 与断点恢复（`WAITING_USER` 已预留）、RAG 检索槽位、滚动摘要压缩、逐轮（round）轨迹、模型金额台账（`maxCost` 已预留）、Micrometer/OTel GenAI 观测、轨迹断言评测。

## 6. 验证记录

在 Windows + JDK 21.0.12 + Maven 3.9.16 下实测：

- 两个工程 `mvn -DskipTests package` 均为 BUILD SUCCESS；
- Agent 同步接口返回 `status=DONE`，含 `steps`；
- Agent SSE 输出 `started → delta*14 → completed`；
- 经调用方转发同步/流式均正常；
- 同一 `conversationId` 第二次调用时 `historyMessages` 递增，证明记忆生效；
- `/tools` 返回 `queryOrderStatus`、`getCurrentTime`。
