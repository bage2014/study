---
title: "历年真题与模拟试题"
summary: "文件命名： （真题）/ （模拟） 全部 18 份文件已填充真实题目内容（约 12 万字），可直接刷题。"
category: papers
tags: [真题, 案例分析, 模拟题]
date: 2026-11-21
level: advanced
access: public
---

> 文件命名：`{年份}-{科目}.md`（真题）/ `mock-{N}-2026.md`（模拟）
> 全部 18 份文件已填充真实题目内容（约 12 万字），可直接刷题。
> ★ 拓展手册：刷完每套真题，错题涉及的知识点查 [notes/11-papers-supplement.md](#/exam/notes-11-papers-supplement)（五年汇总 + 公式卡 + 案例套路 + 论文论据 + 混淆清单）。

---

## ★ 如何开始刷题（必看）

### 第一步：明确目标

- **合格线**：三科一次性全部 ≥ 45/75 才算通过
- **目标分**：上午 55+ / 案例 50+ / 论文 50+（留安全边际）
- **节奏**：阶段 2 起每周 1 套真题，阶段 3 二刷，阶段 4 全套模考

### 第二步：刷题推荐顺序（按 ROI 排序）

> 优先做机考改革后（2023+）的真题，题型与 2026 考试最接近

| 顺序 | 文件 | 理由 |
|------|------|------|
| ① 最新 | [2026-morning.md](#/exam/past-papers-morning-2026-morning) + [2026-case.md](#/exam/past-papers-afternoon-case-2026-case) + [2026-essay.md](#/exam/past-papers-afternoon-essay-2026-essay) | **最新真题（上 5/23 + 下 10/24 两批）**，AI 含量极高：大模型幻觉治理、数据湖、向量库、移动端 AI 测试、AIOps、嵌入式+AI；命题转向场景识别与方案比较 |
| ② 必做 | [2025-morning.md](#/exam/past-papers-morning-2025-morning) + [2025-case.md](#/exam/past-papers-afternoon-case-2025-case) + [2025-essay.md](#/exam/past-papers-afternoon-essay-2025-essay) | 含大模型/Serverless/云原生/AI 测试等高频考点 |
| ③ 必做 | [2024-morning.md](#/exam/past-papers-morning-2024-morning) + [2024-case.md](#/exam/past-papers-afternoon-case-2024-case) + [2024-essay.md](#/exam/past-papers-afternoon-essay-2024-essay) | 真题原文最完整（含完整答案卡 + 解析） |
| ④ 推荐 | [2023-morning.md](#/exam/past-papers-morning-2023-morning) + [2023-case.md](#/exam/past-papers-afternoon-case-2023-case) + [2023-essay.md](#/exam/past-papers-afternoon-essay-2023-essay) | 含边云协同、多源集成等近年新主题 |
| ⑤ 补充 | [2022-morning.md](#/exam/past-papers-morning-2022-morning) + [2022-case.md](#/exam/past-papers-afternoon-case-2022-case) + [2022-essay.md](#/exam/past-papers-afternoon-essay-2022-essay) | 含湖仓一体、区块链 |
| ⑥ 补充 | [2021-morning.md](#/exam/past-papers-morning-2021-morning) + [2021-case.md](#/exam/past-papers-afternoon-case-2021-case) + [2021-essay.md](#/exam/past-papers-afternoon-essay-2021-essay) | 含 AOP、企业集成平台 ESB |
| ⑦ 模考 | [mock-01-2026.md](#/exam/past-papers-mock-mock-01-2026) | 侧重 Web 高并发 |
| ⑧ 模考 | [mock-02-2026.md](#/exam/past-papers-mock-mock-02-2026) | 侧重架构风格/ATAM |
| ⑨ 模考 | [mock-03-2026.md](#/exam/past-papers-mock-mock-03-2026) | 侧重数据库/分布式/云原生 |

### 第三步：刷题三阶段策略

| 阶段 | 时间 | 任务 | 通过标准 |
|------|------|------|----------|
| 阶段 2 第一遍 | 9/14-10/11 | 2024+2025 三科真题，不限时，错题归档到 notes/ | 求正确率 60%+ |
| 阶段 3 二刷 | 10/12-11/01 | 2024+2025 限时二刷 + 2021-2023 一刷 + mock-01 | 上午稳定 50+ / 案例 45+ |
| 阶段 4 模考 | 11/02-11/06 | mock-02 + mock-03 完整三科限时模考 | 三科均 50+ |

### 第四步：每套真题的标准刷题流程

1. **限时模拟**：上午 150min / 案例 90min / 论文 120min（严格按考试时长）
2. **对答案**：把错题在文件末尾"个人复盘"表里记录
3. **归档错题**：按章节归到 notes/ 对应文件的"错题归档"表
4. **二刷**：1 周后限时重做，记录新得分到"二刷记录"
5. **打勾**：在本 README 索引表里把 ☐ 改成 ☑

---

## ★ 核心题目大纲（高频考点速查）

> 按 6 年真题（2021-2026）统计出的高频考点 + 对应真题题号索引
> 考前 1 周重点回看这些题

### 一、上午综合知识高频考点（按出现频次降序）

| 考点 | 6 年出现次数 | 典型题（年份-题号） | 重点笔记 |
|------|--------------|---------------------|----------|
| 软件架构风格 | ★★★★★ | 2024-#25/26, 2025-#29 | [cheatsheet-architecture-styles.md](#/exam/notes-cheatsheet-architecture-styles) |
| 质量属性六要素 | ★★★★★ | 2024-#75, 2025-#31-35 | [cheatsheet-quality-tactics.md](#/exam/notes-cheatsheet-quality-tactics) |
| 设计模式分类 | ★★★★★ | 2024-#45/46, 2025-#37 | [cheatsheet-design-patterns.md](#/exam/notes-cheatsheet-design-patterns) |
| CMMI 5 级 | ★★★★ | 2024-#1, 2025-#3 | [02-software-engineering.md](#/exam/notes-02-software-engineering) |
| 死锁四条件 + 银行家 | ★★★★ | 2024-#3, 2025-#23 | [01-computer-basics.md](#/exam/notes-01-computer-basics) |
| UML 9 图 + 关系 | ★★★★ | 2024-#43, 2025-#36 | [04-system-modeling.md](#/exam/notes-04-system-modeling) |
| 路由器/交换机 OSI 层 | ★★★ | 2024-#4 | [01-computer-basics.md](#/exam/notes-01-computer-basics) |
| ATAM 九步 | ★★★ | 2024-#55 | [03-architecture-core.md](#/exam/notes-03-architecture-core) |
| 微服务断路器状态 | ★★★ | 2025-#12 | [05-emerging-tech.md](#/exam/notes-05-emerging-tech) |
| 关系代数（选择/投影/连接） | ★★★ | 2025-#7 | [01-computer-basics.md](#/exam/notes-01-computer-basics) |
| 4+1 视图 | ★★★ | 2025-#19/20 | [03-architecture-core.md](#/exam/notes-03-architecture-core) |
| 内聚类型排序 | ★★★ | 2025-#6 | [02-software-engineering.md](#/exam/notes-02-software-engineering) |
| 数据库三级模式 | ★★★ | 2025-#27/28 | [01-computer-basics.md](#/exam/notes-01-computer-basics) |
| 净室软件工程 | ★★ | 2024-#6, 2025-#21 | [02-software-engineering.md](#/exam/notes-02-software-engineering) |
| ERP 三流 | ★★ | 2025-#18 | [02-software-engineering.md](#/exam/notes-02-software-engineering) |
| 大模型 Transformer | ★★ | 2025-#24 | [05-emerging-tech.md](#/exam/notes-05-emerging-tech) |
| 奈奎斯特定理 | ★★ | 2025-#14 | [01-computer-basics.md](#/exam/notes-01-computer-basics) |
| 外观设计专利 | ★★ | 2024-#1 | [02-software-engineering.md](#/exam/notes-02-software-engineering) |
| PV 操作 / 资源计算 | ★★ | 2024-#5, 2025-#23 | [01-computer-basics.md](#/exam/notes-01-computer-basics) |
| 英语 5 题（质量属性场景） | ★★★★★ | 2025-#31-35 | [cheatsheet-quality-tactics.md](#/exam/notes-cheatsheet-quality-tactics) |
| 架构三要素（构件/连接件/配置） | ★★★ | 2026下-#1 | [03-architecture-core.md](#/exam/notes-03-architecture-core) |
| 架构动态性（结构 vs 体系） | ★★★ | 2026下-#6 | [03-architecture-core.md](#/exam/notes-03-architecture-core) |
| 架构坏味道（循环依赖/共变耦合） | ★★★ | 2026下-#7/8 | [03-architecture-core.md](#/exam/notes-03-architecture-core) |
| 探索场景 / 权衡点 / 敏感点 | ★★★ | 2026下-#9/10 | [cheatsheet-quality-tactics.md](#/exam/notes-cheatsheet-quality-tactics) |
| CBAM（成本收益） | ★★ | 2026下-#11 | [03-architecture-core.md](#/exam/notes-03-architecture-core) |
| 阿姆达尔定律（加速比） | ★★★ | 2026下-#20/21 | [01-computer-basics.md](#/exam/notes-01-computer-basics) |
| 可靠度串并联 / 可用性 | ★★★ | 2026下-#22-25 | [06-security-reliability.md](#/exam/notes-06-security-reliability) |
| 关联规则（支持度/置信度） | ★★★ | 2026下-#27 | [09-math-and-mgmt.md](#/exam/notes-09-math-and-mgmt) |
| 等价类/边界值 | ★★★ | 2026下-#29-31 | [02-software-engineering.md](#/exam/notes-02-software-engineering) |
| 缺陷检出率 / 可测试性 | ★★★ | 2026下-#32/35 | [02-software-engineering.md](#/exam/notes-02-software-engineering) |
| SM4 对称 / 数字签名 | ★★★ | 2026下-#52-55 | [06-security-reliability.md](#/exam/notes-06-security-reliability) |
| 知识图谱实体链接 | ★★ | 2026下-#59 | [05-emerging-tech.md](#/exam/notes-05-emerging-tech) |
| K-means 初始中心敏感 | ★★ | 2026下-#62 | [05-emerging-tech.md](#/exam/notes-05-emerging-tech) |
| 标记耦合（特征耦合） | ★★ | 2026下-#70 | [02-software-engineering.md](#/exam/notes-02-software-engineering) |
| 英语（黑板架构） | ★★★★★ | 2026下-#71-75 | [cheatsheet-english-glossary.md](#/exam/notes-cheatsheet-english-glossary) |

### 二、下午案例必考 5 大题型（2026 起位序不再固定）

> ⚠️ 2024-2025 年五大题型位序固定（质量属性/UML/嵌入式/数据库/Web）；**2026 年打破固定位序**，IoT、Redis、推荐、云边、UML、嵌入式出现位置随机，但**内核考点不变**。下表"2026 主题"标注当年实际出现位置。

| 试题 | 经典主题 | 必考套路 | 2026 实际主题 | 真题索引 |
|------|----------|----------|---------------|----------|
| **试题一** | 质量属性 + 架构风格 | 给 8-12 条需求→识别质量属性→对比两种风格→补架构图 | 上：入侵检测（质量属性+管道vs批处理）；下：AQI（六要素+集群性能优化） | [2024-#1](#/exam/past-papers-afternoon-case-2024-case) [2025-#1](#/exam/past-papers-afternoon-case-2025-case) [2026](#/exam/past-papers-afternoon-case-2026-case) |
| **试题二** | UML / 设计模式 / 数据库 | 用例/类/活动图、范式、缓存 | 上：IoT+时序库+MQTT QoS；下：Redis 主从+哨兵 | [2024-#2](#/exam/past-papers-afternoon-case-2024-case) [2025-#2](#/exam/past-papers-afternoon-case-2025-case) [2026](#/exam/past-papers-afternoon-case-2026-case) |
| **试题三** | 嵌入式 / Web | 调度、实时 OS、高并发 | 上：Redis 超卖+悲观/乐观锁；下：长尾推荐+支付安全 | [2024-#3](#/exam/past-papers-afternoon-case-2024-case) [2025-#3](#/exam/past-papers-afternoon-case-2025-case) [2026](#/exam/past-papers-afternoon-case-2026-case) |
| **试题四** | 数据库 / 分布式 | 范式、2PC、云边协同 | 上：AIoT 云边协同四层架构；下：UML 六关系+活动/通信图 | [2024-#4](#/exam/past-papers-afternoon-case-2024-case) [2025-#4](#/exam/past-papers-afternoon-case-2025-case) [2026](#/exam/past-papers-afternoon-case-2026-case) |
| **试题五** | Web 架构 / 微服务 | DDD、服务治理、缓存 | 上：DFD+推荐冷启动+知识图谱；下：嵌入式+AI 辅助开发+分层 | [2024-#5](#/exam/past-papers-afternoon-case-2024-case) [2025-#5](#/exam/past-papers-afternoon-case-2025-case) [2026](#/exam/past-papers-afternoon-case-2026-case) |

### 三、下午论文 2021-2026 全部论题速查（约 36 个）

> 高频主题，4 选 1 中至少有 1 题考架构
> 覆盖对应模板：essays/templates/01-05
> ⚠️ 2026 为回忆版，下半年第 4 题暂缺；上半年另有回忆版本含"软件架构风格"

| 年份 | 试题一 | 试题二 | 试题三 | 试题四 | 对应模板 |
|------|--------|--------|--------|--------|----------|
| 2026 下 | 数据湖 | 大模型幻觉治理 | IT 运维 / AIOps | 回忆不全 | 04-db |
| 2026 上 | 移动端 AI 测试 | 高并发系统架构 | 向量数据库 / RAG | 六边形架构 | 01/02/04 |
| 2025 下 | 性能测试 | 秒杀 | Serverless | 云原生数据库 | 01-web-arch |
| 2025 上 | AI 测试 | 负载均衡 | 事件驱动 | 多模型数据库 | 01-web-arch |
| 2024 下 | SOA | 软件维护 | 多源异构数据集成 | 分布式事务 | 02/04/05 |
| 2024 上 | Lambda 架构 | 云原生 DevOps | 单元测试 | MDA | 05-micro |
| 2023 | 可靠性分析 | 面向对象分析 | 多数据源集成 | 边云协同 | 03-quality |
| 2022 | 构件开发 | 软件维护 | 区块链 | 湖仓一体 | 02-arch |
| 2021 | AOP | 系统安全架构 | 企业集成平台 ESB | 微服务 | 05-micro |

### 四、论文必备主题（按 6 年命中率）

| 主题 | 6 年命中次数 | 必备模板 | 论据来源 |
|------|--------------|----------|----------|
| 微服务 / SOA | 5 次 | [05-microservices.md](#/exam/essays-templates-05-microservices) | 项目案例库 A |
| 架构风格选择（含六边形） | 5 次 | [02-architecture-style.md](#/exam/essays-templates-02-architecture-style) | 案例库 A |
| Web 高并发 / 负载均衡 | 5 次 | [01-web-architecture.md](#/exam/essays-templates-01-web-architecture) | 案例库 A |
| 数据库架构 / 数据集成（向量库/数据湖） | 5 次 | [04-database-optimization.md](#/exam/essays-templates-04-database-optimization) | 案例库 A |
| 质量属性 / ATAM / 可靠性 | 3 次 | [03-quality-attributes.md](#/exam/essays-templates-03-quality-attributes) | 案例库 A |
| **AI 主题（2026 新趋势）** | 4 次（2025 起） | 01/02/04 + [11-papers-supplement §七](#/exam/notes-11-papers-supplement) | 案例库 A |
| 测试 / 运维（含 AIOps） | 3 次 | [01-web-architecture.md](#/exam/essays-templates-01-web-architecture) | 案例库 A |

---

## ★ 真题示例（典型题目速览）

> 以下为仓库内已填充真题的原文节选，便于快速了解题型风格与难度
> 完整题目见对应年份文件

### 一、上午综合知识示例（3 道典型题）

#### 【例 1】2024 年第 1 题 - 知识产权

一项外观设计专利里面相似外观设计最多有（）个。

A. 10　　B. 6　　C. 8　　D. 5

**答案：A**
解析：根据《专利法实施细则》第二十七条规定，一件外观设计专利申请中的相似外观设计不得超过 10 项。
考点：知识产权-专利法

#### 【例 2】2024 年第 3 题 - 操作系统死锁

下列选项中不能作为预防死锁措施的是（）。

A. 破坏"循环等待"条件　　B. 破坏"不可抢占"条件　　C. 破坏"互斥"条件　　D. 破坏"请求和保持"条件

**答案：C**
解析：互斥条件是资源使用的基本特性，无法破坏，因此不能作为预防死锁的措施。
考点：操作系统-死锁预防

#### 【例 3】2024 年第 5 题 - 操作系统资源计算

操作系统中有 5 个进程，若每个进程最多可同时访问 2 个资源，为了不发生死锁，至少需要（）个资源。

A. 5　　B. 6　　C. 8　　D. 10

**答案：B**
解析：公式 R ≥ P × (N − 1) + 1 = 5 × 1 + 1 = 6。
考点：操作系统-死锁/资源分配

> 更多上午真题见 [morning/](morning/) 目录各年份文件，每份 75 题 + 答题卡 + 解析

---

### 二、下午案例分析示例（试题一真题原文节选）

#### 【真题】2024 年试题一 - 质量属性 + 架构风格对比（手机 IDE）

**【说明】** 某软件公司为某品牌手机厂商开发一套手机应用程序集成开发环境（IDE）。需求描述如下：

a. 需要支持和兼容该厂商的全系列硬件。
b. 集成开发环境的界面需要与 Android 平台上主流开发工具的界面风格保持一致。
c. 支持相关开发数据在云端存储，需要保证在云端存储数据的机密性和完整性。
d. 支持用户备份和加载配置。
e. 支持不同模型的自动转换，对于包含 50 个对象的设计模型，转换为代码框架时所消耗时间不超过 5 秒。
f. 能够连续运行的时间不小于 360 小时，意外退出后能够在 10 秒之内自动重启。
g. 集成开发环境具有丰富的插件库。
h. 支持代码调试功能，开发人员可以设置断点并启动调试，能通过变量监视器查看当前变量取值。

架构师小张认为应采用管道-过滤器（Pipe-Filter）架构风格，资深架构师王工认为应采用数据仓储（Data Repository）架构风格。公司最终采用了王工的方案。

**【问题 1】（10 分）** 识别质量属性，填写下表（1）~（5）。

| 序号 | 需求描述 | 质量属性 |
|------|----------|----------|
| （1） | f：连续运行 360 小时/10 秒重启 | 可用性 |
| （2） | e：50 对象转换不超过 5 秒 | 性能 |
| （3） | g：丰富的插件库 | 可修改性 |
| （4） | h：调试断点、变量监视 | 易用性 |
| （5） | b：界面风格与 Android 一致 | 易用性 |

**【问题 2】（7 分）** 从交互方式、数据结构、控制结构、扩展方法 4 方面比较两种架构风格。

| 对比维度 | 管道-过滤器风格 | 数据仓储风格 |
|----------|----------------|-------------|
| 交互方式 | 顺序/链式 | （1）星型（以仓储为中心辐射） |
| 数据结构 | （2）数据流 | 集中式结构化共享数据 |
| 控制结构 | （3）数据流驱动 | 事件驱动/显式调用 |
| 扩展方法 | 新增过滤器 | （4）模型适配 |

**【参考答案】**
- (1) 星型（仓库风格，所有模块连接中央仓储呈辐射状）
- (2) 数据流（管道-过滤器风格，过滤器间通过管道传递流式数据）
- (3) 数据流驱动（管道-过滤器，数据到达即触发过滤器执行）
- (4) 模型适配（仓库风格，新增模块只需适配仓储数据模型）

**【问题 3】（8 分）** 填写数据仓库架构图（1）~（4）空白。

**【参考答案】** (1) 语法结构树（AST/符号表，中央数据仓储）(2) 编辑器 (3) 适配器 (4) 应用模拟器工具

> 完整 5 大题见 [2024-case.md](#/exam/past-papers-afternoon-case-2024-case)，案例套路每年一致：质量属性+架构风格 → UML/设计模式 → 嵌入式 → 数据库 → Web/微服务

---

### 三、下午论文示例（论题原文 + 范文要点）

#### 【真题】2025 年下半年 试题一 - 论系统性能测试技术及其应用

**【说明】** 随着互联网应用规模化、业务场景复杂化，系统在高并发、大数据量场景下的性能表现直接影响用户体验与业务连续性——响应延迟、并发处理能力不足、资源耗尽等问题可能导致用户流失或重大业务损失。性能测试作为软件质量保障的核心环节，通过模拟真实业务负载验证系统的响应速度、吞吐量、稳定性等关键指标，提前发现性能瓶颈并支撑系统优化，是保障系统上线后稳定运行的重要手段。

**【要求】** 请围绕"论系统性能测试技术及其应用"论题，依次从以下三个方面进行论述：

1. 概要叙述你参与管理和开发的软件项目以及你在其中所担任的主要工作。
2. 详细论述性能测试的核心类型（如负载测试、压力测试、并发测试等）、关键指标（如响应时间、吞吐量、资源利用率等）及核心流程，并说明各环节如何协同实现"验证性能达标、定位性能瓶颈"的核心目标。
3. 结合你具体参与的项目，说明性能测试方案的设计依据、落地过程中的关键挑战及应对措施，以及测试后的优化效果。

**【范文要点】**
1. 三级负载均衡（DNS 轮询 → LVS DR → Nginx 七层）+ 健康检查 + 灰度路由
2. 多级缓存体系（CDN → Nginx proxy_cache → Caffeine 本地 → Redis Cluster），穿透用布隆过滤器、击穿用互斥锁+永不过期、雪崩用过期时间随机打散
3. 读写分离+分库分表（1 主 4 从 + ShardingSphere 32×32 哈希分片 + Snowflake 全局 ID）

**量化指标**：QPS 1 万 → 10 万；P99 800ms → 150ms；SLA 99.99%；主库 CPU 95% → 30%

> 对应模板：[01-web-architecture.md](#/exam/essays-templates-01-web-architecture)
> 完整论题见 [2025-essay.md](#/exam/past-papers-afternoon-essay-2025-essay)（含 8 个论题 + 范文要点）

---

## 索引总表（刷题勾选用）

### 上午综合知识（75 题单选，150 分钟，合格 45）

| 年份 | 文件 | 题量 | 第一遍 | 二刷 | 得分 |
|------|------|------|--------|------|------|
| 2021 | [2021-morning.md](#/exam/past-papers-morning-2021-morning) | 75 | ☐ | ☐ | /75 |
| 2022 | [2022-morning.md](#/exam/past-papers-morning-2022-morning) | 75 | ☐ | ☐ | /75 |
| 2023 | [2023-morning.md](#/exam/past-papers-morning-2023-morning) | 75 | ☐ | ☐ | /75 |
| 2024 | [2024-morning.md](#/exam/past-papers-morning-2024-morning) | 75 | ☐ | ☐ | /75 |
| 2025 | [2025-morning.md](#/exam/past-papers-morning-2025-morning) | 75 | ☐ | ☐ | /75 |
| 2026 上 | [2026-morning.md](#/exam/past-papers-morning-2026-morning) | 75（要点） | ☐ | ☐ | /75 |
| 2026 下 | [2026-morning.md](#/exam/past-papers-morning-2026-morning) | 70（解析） | ☐ | ☐ | /70 |

### 下午案例分析（5 大题，90 分钟，合格 45）

| 年份 | 文件 | 题量 | 完成 | 得分 |
|------|------|------|------|------|
| 2021 | [2021-case.md](#/exam/past-papers-afternoon-case-2021-case) | 5 | ☐ | /75 |
| 2022 | [2022-case.md](#/exam/past-papers-afternoon-case-2022-case) | 5 | ☐ | /75 |
| 2023 | [2023-case.md](#/exam/past-papers-afternoon-case-2023-case) | 5 | ☐ | /75 |
| 2024 | [2024-case.md](#/exam/past-papers-afternoon-case-2024-case) | 5 | ☐ | /75 |
| 2025 | [2025-case.md](#/exam/past-papers-afternoon-case-2025-case) | 5 | ☐ | /75 |
| 2026 上 | [2026-case.md](#/exam/past-papers-afternoon-case-2026-case) | 5 | ☐ | /75 |
| 2026 下 | [2026-case.md](#/exam/past-papers-afternoon-case-2026-case) | 5 | ☐ | /75 |

### 下午论文（4 选 1，120 分钟，合格 45）

| 年份 | 文件 | 论题数 | 完成 | 得分 |
|------|------|--------|------|------|
| 2021 | [2021-essay.md](#/exam/past-papers-afternoon-essay-2021-essay) | 4 | ☐ | /75 |
| 2022 | [2022-essay.md](#/exam/past-papers-afternoon-essay-2022-essay) | 4 | ☐ | /75 |
| 2023 | [2023-essay.md](#/exam/past-papers-afternoon-essay-2023-essay) | 4 | ☐ | /75 |
| 2024 | [2024-essay.md](#/exam/past-papers-afternoon-essay-2024-essay) | 8（上下半年） | ☐ | /75 |
| 2025 | [2025-essay.md](#/exam/past-papers-afternoon-essay-2025-essay) | 8（上下半年） | ☐ | /75 |
| 2026 上 | [2026-essay.md](#/exam/past-papers-afternoon-essay-2026-essay) | 4 | ☐ | /75 |
| 2026 下 | [2026-essay.md](#/exam/past-papers-afternoon-essay-2026-essay) | 3（第 4 题待补） | ☐ | /75 |

### 综合模拟试题（三科一体）

| 套号 | 文件 | 侧重 | 用途 | 完成 |
|------|------|------|------|------|
| 第 1 套 | [mock-01-2026.md](#/exam/past-papers-mock-mock-01-2026) | Web 高并发/微服务 | 阶段 3 中期验收（10/18） | ☐ |
| 第 2 套 | [mock-02-2026.md](#/exam/past-papers-mock-mock-02-2026) | 架构风格/质量属性/ATAM | 阶段 4 模考 1（11/02） | ☐ |
| 第 3 套 | [mock-03-2026.md](#/exam/past-papers-mock-mock-03-2026) | 数据库/分布式/云原生 | 阶段 4 模考 2（11/04） | ☐ |

---

## 真题数据统计

- **总文件数**：21 份（2021-2025 各 3 份 + 2026 上下半年 3 份 + 3 套模拟）
- **总题量**：上午 75×5 + 2026 两批（75 要点 + 70 解析）≈ **745 题**；案例 5×5 + 2026 两批 10 大题 = **35 大题**；论文 28 + 2026 七题 = **35 论题**
- **总字数**：约 14 万字
- **真实题目原文**：2024/2025 上午 + 案例 + 论文，2026 上下半年三科回忆版（题干表述可能有出入）
- **构造题目**：2021-2023 上午 + 案例按真题标准结构构造，考点分布与真实考试一致

---

## 目录结构

```
past-papers/
├── README.md                      本文件（含刷题指南+核心大纲）
├── morning/                       上午综合（每份 75 题 + 答题卡 + 解析）
│   ├── 2021-morning.md  23K
│   ├── 2022-morning.md  26K
│   ├── 2023-morning.md  44K
│   ├── 2024-morning.md  24K  ← 含完整答案卡 + 5 题真题原文
│   ├── 2025-morning.md  23K  ← 含 28 题真题原文回忆版
│   └── 2026-morning.md  20K  ← 上 5/23 + 下 10/24，下卷 70 题逐题解析
├── afternoon-case/                下午案例（每份 5 大题 + 参考答案）
│   ├── 2021-case.md  13K
│   ├── 2022-case.md  12K
│   ├── 2023-case.md  11K
│   ├── 2024-case.md  13K  ← 含 2024 真题原文（IDE/AUTOSAR/DDD）
│   ├── 2025-case.md  14K  ← 含 2025 真题原文（大模型训练/状态模式/RM-EDF）
│   └── 2026-case.md  36K  ← 上下半年 10 大题 + 参考答案
├── afternoon-essay/               下午论文（每份 4-8 论题 + 范文要点）
│   ├── 2021-essay.md  9K   AOP/安全/ESB/微服务
│   ├── 2022-essay.md  9K   构件/维护/区块链/湖仓一体
│   ├── 2023-essay.md  9K   可靠性/OO/集成/边云
│   ├── 2024-essay.md  15K  Lambda/DevOps/单测/MDA + SOA/维护/集成/分布式事务
│   ├── 2025-essay.md  16K  AI测试/负载均衡/事件驱动/多模型 + 性测/秒杀/Serverless/云原生DB
│   └── 2026-essay.md  16K  移动端AI测试/高并发/向量库/六边形 + 数据湖/幻觉治理/AIOps
└── mock/                          综合模拟卷（三科一体）
    ├── mock-01-2026.md  35K  Web 高并发侧重
    ├── mock-02-2026.md  35K  架构风格/ATAM 侧重
    └── mock-03-2026.md  34K  数据库/分布式侧重
```

---

## 真题获取来源（补充校对用）

| 来源 | 链接 | 说明 |
|------|------|------|
| 软考通 APP | 应用商店下载 | 题库全，免费，推荐 |
| 希赛网 | edu.educity.cn | 历年真题在线 + 解析 |
| 信管网 | www.cnitpm.com | 真题 + 解析 |
| 51CTO 学院 | 51cto.com | 付费但解析详细 |
| CSDN 专栏 | blog.csdn.net/xiangwangxiangwang | 2024/2025 回忆版 + 解析 |
| CSDN cooldream2009 | blog.csdn.net/cooldream2009 | 2026 下上午 70 题逐题解析 |
| 环球青藤 | hqwx.com | 2026 上/下三科真题回忆版 + 考情分析 |

> 本仓库已整合上述来源的真题原文与解析，可独立刷题。如对答案有疑问，可对照原网站交叉验证。

---

## 刷题阶段规划（2026 已考完，按下一轮 2027 上调整）

| 阶段 | 时间 | 任务 | 通过标准 |
|------|------|------|----------|
| 阶段 1 最新真题 | 第 1-2 周 | **2026 上下半年三科**，重点看 AI 新场景与命题转向 | 上午 55+ / 案例 45+ |
| 阶段 2 第一遍 | 第 3-5 周 | 2024+2025 三科真题，不限时，错题归档到 notes/ | 正确率 60%+ |
| 阶段 3 二刷 | 第 6-8 周 | 2024+2025 限时二刷 + 2021-2023 一刷 + mock-01 | 上午 50+ / 案例 45+ |
| 阶段 4 模考 | 考前 2 周 | mock-02 + mock-03 完整三科限时模考 | 三科均 50+ |

---

## 文件使用规范

- 每个上午综合文件含「答题卡 / 题目 / 高频考点统计 / 个人复盘」四段
- 每个案例文件含「5 大题说明+问题+参考答案 / 高频考点统计 / 个人复盘」
- 每个论文文件含「4-8 论题原文+三方面要求 / 范文要点 / 我的选择 / 个人复盘」
- 复盘必填：做题日期、用时、得分、错题数、薄弱章节
- 二刷时在本 README 索引表 ☐ → ☑ 并记录新得分

---

## 推荐刷题节奏模板（每周）

| 时段 | 工作日 | 周末 |
|------|--------|------|
| 周一-周四 晚 20:00-22:00 | 1 套上午综合（限时 150min 必做） | - |
| 周五 晚 20:00-22:00 | 1 套案例（限时 90min） | - |
| 周六 上午 | - | 整套真题模拟（上午+案例） |
| 周六 下午 | - | 论文练习（限时 120min） |
| 周日 晚 | - | 本周错题复盘 + 归档 + 调整下周 |
