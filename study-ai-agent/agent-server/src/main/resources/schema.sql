-- Agent 运行记录：一次 run 一行，是"可复现 + 成本台账 + 审计"的主表
create table if not exists agent_run
(
    run_id           varchar(64)  primary key,
    conversation_id  varchar(64)  not null,
    tenant_id        varchar(64),
    user_id          varchar(64),
    user_input       clob,
    answer           clob,
    status           varchar(32)  not null,
    stop_reason      varchar(64),
    prompt_version   varchar(32),
    model            varchar(64),
    input_tokens     int default 0,
    output_tokens    int default 0,
    started_at       timestamp    not null,
    finished_at      timestamp
);

-- 轨迹表：上下文装配、模型调用、工具调用逐条落库，用于复盘与断点续跑
create table if not exists agent_step
(
    step_id      varchar(64) primary key,
    run_id       varchar(64) not null,
    seq          int         not null,
    step_type    varchar(32) not null,
    name         varchar(128),
    status       varchar(32),
    detail       clob,
    duration_ms  bigint default 0,
    created_at   timestamp   not null
);

create index if not exists idx_agent_step_run on agent_step (run_id, seq);
