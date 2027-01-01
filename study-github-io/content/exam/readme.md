---
title: "软考高级 - 系统架构设计师 备考仓库"
summary: "目标：通过系统架构设计师（2026 已考；下一个窗口 2027 上半年） 起点：2026-08-17"
category: overview
tags: [软考, 考试说明, 系统架构设计师]
date: 2026-12-03
level: basic
access: public
---

> 目标：通过系统架构设计师（2026 已考；下一个窗口 2027 上半年）
> 起点：2026-08-17
> 基础：Java 老手，已有软件设计师中级
> 最新：2026 上下半年三科真题回忆版已入库（[2026 真题](#/exam/past-papers-readme)）

## ★ 复习顺序（如何阅读本仓库）

> 新会话 / 不知道该干嘛时，按这张表走。与 [3 个月学习计划](#/exam/docs-spec-study-plan-20260817) 的 4 阶段一一对应。

| 步骤 | 做什么 | 用哪些文件（按序） | 对应阶段 |
|------|--------|--------------------|----------|
| ① 读规划 | 搞清考什么、怎么考、时间怎么分 | [考试说明](#/exam/docs-spec-exam-overview-20260817) → [复习思路](#/exam/docs-spec-review-strategy-20260817) → [学习计划](#/exam/docs-spec-study-plan-20260817) → [资料清单](#/exam/docs-spec-resources-20260817) | 开局一次 |
| ② 建框架 | 通读章节笔记，先混脸熟不抠细节 | notes/01 → 02 → 03 → 04 → 05 → 06 → 08 → 09 → 10（[00 案例库](#/exam/notes-00-project-casebank) 随时填，别攒到最后） | 阶段 1 |
| ③ 背 L1 | 每天默写 4 张速记表，各 15 分钟 | [架构风格](#/exam/notes-cheatsheet-architecture-styles) / [质量属性+战术](#/exam/notes-cheatsheet-quality-tactics) / [设计模式](#/exam/notes-cheatsheet-design-patterns) / [英语词汇](#/exam/notes-cheatsheet-english-glossary) | 阶段 1 起，每天 |
| ④ 刷真题 | 按年倒序刷题，错题归档回 notes/ | [past-papers/README.md](#/exam/past-papers-readme)（内含 ①→⑨ 刷题顺序表：2026 → 2025 → 2024 → 2023 → 2022 → 2021 → mock×3）；错题涉及的知识点查 [11-真题拓展手册](#/exam/notes-11-papers-supplement) | 阶段 1-4 主体 |
| ⑤ 写论文 | 填案例库 → 套模板 → 限时成文 | [00 案例库](#/exam/notes-00-project-casebank) → [07-essay-topics](#/exam/notes-07-essay-topics) → [essays/templates/ 01-05](#/exam/essays-readme)（每周 1 篇，按 [评分表](#/exam/essays-readme) 自评） | 阶段 2 末起 |

**单日节奏**：早 15min 默写 cheatsheet → 晚 1-2h 专题笔记 / 真题 → 周末整套模拟 + 周日晚在 [进度记录](#/exam/docs-changelog-progress-20260817) 打卡。

**优先级口诀**：案例库 > cheatsheet > 架构核心(03) > 真题 > 其余笔记。时间不够先砍 09/10 这类纯记忆章节（考前 1 周突击即可）。

## 快速导航

### 规划层（必看）

| 入口 | 说明 |
|------|------|
| [考试说明](#/exam/docs-spec-exam-overview-20260817) | 三科结构 / 考点分布 / 合格线 |
| [3 个月学习计划](#/exam/docs-spec-study-plan-20260817) | 12 周排期（4 阶段） |
| [复习思路](#/exam/docs-spec-review-strategy-20260817) | 方法论 + 三科策略 + Java 优势转化 |
| [资料清单](#/exam/docs-spec-resources-20260817) | 教材 / 视频 / 真题来源 / 预算 |
| [进度记录](#/exam/docs-changelog-progress-20260817) | 每周打卡 + 错题统计 |

### 学习笔记（notes/）

| 文件 | 核心内容 | 优先级 |
|------|----------|--------|
| [00-project-casebank.md](#/exam/notes-00-project-casebank) | 项目案例库（论文通用素材） | ★ 最高，先填 |
| [03-architecture-core.md](#/exam/notes-03-architecture-core) | 架构核心：14 风格 / 质量属性 / ATAM / 中间件 | ★★★ 必背 |
| [02-software-engineering.md](#/exam/notes-02-software-engineering) | 软工：开发模型对比 / UML 关系 / 测试 / 维护 | ★★★ |
| [05-emerging-tech.md](#/exam/notes-05-emerging-tech) | 新兴：云/大数据/微服务/AI/区块链/分布式理论 | ★★★ |
| [06-security-reliability.md](#/exam/notes-06-security-reliability) | 安全+可靠：加密 / PKI / 等保 / MTBF / RAID | ★★ |
| [01-computer-basics.md](#/exam/notes-01-computer-basics) | 计基：CPU / OS / 网络 / 数据库基础 | ★★ |
| [04-system-modeling.md](#/exam/notes-04-system-modeling) | 建模：UML 9 图 / MDA / DFD | ★★ |
| [07-essay-topics.md](#/exam/notes-07-essay-topics) | 论文方法：结构 / 5 篇主题 / 评分要点 | ★★★ |
| [08-embedded-systems.md](#/exam/notes-08-embedded-systems) | 嵌入式：RTOS / RM-EDF 调度 / 优先级反转 / AUTOSAR（案例试题三必考） | ★★★ |
| [09-math-and-mgmt.md](#/exam/notes-09-math-and-mgmt) | 数学与管理：EVM / 关键路径 / 盈亏平衡 / EMV / 图论 / 合同招投标 | ★★ |
| [10-ip-standards-enterprise.md](#/exam/notes-10-ip-standards-enterprise) | 知识产权期限表 + 标准代号 + ERP/EAI/电子政务（纯记忆送分） | ★★ |
| [11-papers-supplement.md](#/exam/notes-11-papers-supplement) | ★ 六年真题汇总与拓展手册：频率总览 + 公式卡 + 案例套路 + 论文论据 + 混淆清单 + 构件/可靠性/数据治理 + 2026 前沿 + 三科考场策略（刷题配套必查，708 行） | ★★★ |

### L1 背诵速记表（cheatsheet，每天默写）

| 文件 | 内容 |
|------|------|
| [架构风格 14 种速记表](#/exam/notes-cheatsheet-architecture-styles) | 5 大类 14 风格对照表 + 7 种补充 + 4 组易混淆对比 + 5 步法答题套路 |
| [质量属性+战术速记表](#/exam/notes-cheatsheet-quality-tactics) | 6 要素 + 6 大属性×战术矩阵 + SLA/MTBF 计算 + 案例答题 5 步法 |
| [设计模式 23 种分类速记表](#/exam/notes-cheatsheet-design-patterns) | 创建 5 / 结构 7 / 行为 11 + 口诀 + 易混淆对比 + 案例高频考法 |
| [专业英语词汇速记表](#/exam/notes-cheatsheet-english-glossary) | 11 类高频术语 + 完形逻辑词 + 答题技巧（上午 #71-75 送分） |

### 论文模板（essays/templates/，阶段 2 起每周一篇）

| 模板 | 主题 | 适用论文题 |
|------|------|------------|
| [01-web-architecture.md](#/exam/essays-templates-01-web-architecture) | Web 高并发（LB + 多级缓存 + DB 优化） | 高并发架构 / 负载均衡缓存 |
| [02-architecture-style.md](#/exam/essays-templates-02-architecture-style) | 架构风格选择与演进（单体→微服务） | 架构风格选择 / 系统重构 |
| [03-quality-attributes.md](#/exam/essays-templates-03-quality-attributes) | 质量属性设计 + ATAM 评估 | 质量属性 / ATAM / 高可用 |
| [04-database-optimization.md](#/exam/essays-templates-04-database-optimization) | 数据库优化（读写分离+分库+NoSQL） | 数据库架构 / 海量数据 |
| [05-microservices.md](#/exam/essays-templates-05-microservices) | 微服务全栈（DDD + 治理 + DevOps） | 微服务 / DDD / 中台 / DevOps |
| [06-ai-rag.md](#/exam/essays-templates-06-ai-rag) | ★ AI 工程化：RAG + 向量库 + 幻觉治理 + 推理优化 | 向量数据库 / RAG / 大模型幻觉治理 / 数据湖 / AIOps / AI 测试（2026 论文四连考） |

### 历年真题与模拟题（past-papers/）

★ 入口：[past-papers/README.md](#/exam/past-papers-readme)（含刷题指南 + 核心大纲 + 勾选追踪）
- 21 份文件已填真实题目（约 14 万字），可直接刷题
- 覆盖：2021-2025 五年真题 + **2026 上下半年三科回忆版**（上午/案例/论文）× 3 套综合模拟卷
- 含：如何开始（4 步法）+ 核心题目大纲（4 张高频考点速查表）+ 推荐刷题顺序
- 2026 重点：AI 论文四连（AI 测试/向量库 RAG/幻觉治理/数据湖）、案例位序打乱、云边协同与 IoT

## 目录结构

```
study-exam/
├── README.md                      本文件（入口）
├── docs/
│   ├── spec/                      规划文档（考试说明/计划/思路/资料）
│   ├── changelog/                 进度记录（progress-日期.md）
│   └── report/                    阶段复盘报告
├── notes/                         学习笔记 + 背诵表
│   ├── 00-project-casebank.md     ★ 项目案例库（优先填）
│   ├── 01~07-*.md                 7 大章节笔记
│   ├── 08-embedded-systems.md     嵌入式（案例试题三必考）
│   ├── 09-math-and-mgmt.md        数学/运筹/项目管理计算
│   ├── 10-ip-standards-*.md       知识产权/标准化/企业信息化
│   ├── 11-papers-supplement.md    ★ 六年真题汇总与拓展手册（刷题配套）
│   └── cheatsheet-*.md            4 张 L1 背诵速记表
├── past-papers/                   真题 + 模拟题（见内部 README 索引）
│   ├── README.md                  ★ 索引总表 + 勾选追踪
│   ├── morning/                   上午综合（2021-2026）
│   ├── afternoon-case/            下午案例（2021-2026）
│   ├── afternoon-essay/           下午论文（2021-2026）
│   └── mock/                      综合模拟卷 × 3 套
└── essays/                        论文练习
    ├── README.md                  流程 + 评分表
    └── templates/                 ★ 5 篇论文模板
```

## 三科合格线（三科一次性全部 ≥ 45/75 才通过）

| 科目 | 题量 | 时长 | 合格线 |
|------|------|------|--------|
| 上午综合知识 | 75 道单选 | 150 分钟 | ≥ 45 |
| 下午案例分析 | 5 道大题（必答） | 90 分钟 | ≥ 45 |
| 下午论文 | 4 选 1，2500 字 | 120 分钟 | ≥ 45 |

## 今日进度（2026-11-21）

- **状态**：2026 下半年考试（10/24）已结束，真题回忆版已全部入库
- **最新动作**：补齐 2026 上下半年三科真题 + 6 年频率统计 + 2026 前沿考点
- **下一步建议**：
  1. 用 [2026 三科真题](#/exam/past-papers-readme) 复盘，重点看 AI 类论文（AI 测试/向量库 RAG/幻觉治理/数据湖）
  2. 对照 [11-真题拓展手册 §〇](#/exam/notes-11-papers-supplement) 检查 6 年高频域是否补齐
  3. 每天默写 4 张 cheatsheet（15 分钟/天）
