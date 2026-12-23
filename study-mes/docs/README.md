# study-mes 知识库

本仓库沉淀 MES（制造执行系统）、BOM（物料清单）、PLM（产品生命周期管理）及通用管理系统相关的知识点、模块说明、业务流程与集成方案。

# TODO
工艺、下料！！这些流程

## 目录结构

```
docs/
├── README.md                          # 知识库导航（本文件）
├── mes/                               # MES 制造执行系统
│   ├── mes-overview-20260816.md       # 概述：定义、定位、价值
│   ├── mes-modules-20260816.md        # 核心模块：生产、质量、设备、库存等
│   └── mes-workflow-20260816.md       # 业务流程：工单、报工、质检、追溯
├── bom/                               # BOM 物料清单
│   ├── bom-overview-20260816.md       # 概述：定义、作用
│   ├── bom-types-20260816.md          # 类型：EBOM/MBOM/SBOM 等
│   └── bom-workflow-20260816.md       # 流程：构建、变更、展开
├── plm/                               # PLM 产品生命周期管理
│   ├── plm-overview-20260816.md       # 概述：定义、定位
│   ├── plm-modules-20260816.md        # 模块：物料、文档、变更、项目管理
│   └── plm-workflow-20260816.md       # 流程：研发、变更、发布
├── management/                        # 通用管理系统
│   └── management-overview-20260816.md # 概述：权限、组织、审批等通用能力
├── integration/                       # 系统集成
│   └── integration-architecture-20260816.md # MES/BOM/PLM/ERP 集成架构
├── tech/                              # 技术实现文档
│   ├── tech-framework-20260816.md             # 框架选型与分层架构
│   ├── tech-data-model-20260816.md            # 核心数据模型设计
│   ├── tech-workorder-state-20260816.md       # 工单状态机实现
│   ├── tech-bom-explode-20260816.md           # BOM 展开算法实现
│   ├── tech-traceability-20260816.md          # 追溯查询实现
│   ├── tech-permission-20260816.md            # 权限与数据权限实现
│   ├── tech-workflow-20260816.md              # 审批工作流实现
│   ├── tech-mdm-sync-20260816.md              # 主数据事件同步实现
│   ├── tech-concurrency-20260816.md           # 报工高并发与编码生成
│   ├── tech-iot-collection-20260816.md        # 设备数据采集（OPC-UA/MQTT）
│   ├── tech-dashboard-20260816.md              # 实时看板与数据聚合
│   ├── tech-quality-spc-20260816.md            # 质量管理与 SPC
│   ├── tech-material-kitting-20260816.md       # 物料齐套与配料
│   ├── tech-oee-20260816.md                    # 设备 OEE 计算
│   ├── tech-file-preview-20260816.md           # 文件存储与预览
│   ├── tech-testing-20260816.md                # 测试策略
│   └── tech-devops-20260816.md                 # 部署与运维
├── processes/                          # 端到端跨系统业务流程
│   ├── process-o2c-20260906.md          # 订单到回款（O2C）
│   ├── process-p2p-20260906.md          # 采购到付款（P2P）
│   ├── process-p2m-20260906.md          # 计划到生产（P2M）
│   └── process-npi-20260906.md          # 新品导入（NPI）
├── demos/                              # 跨系统流程推演（含逐表数据变化）
│   ├── README.md                        # Demo 统一模板与写作约束
│   ├── demo-case-sada-20261116.md       # 贯穿样例：航天 SADA 型号、主数据、编码、断言库
│   ├── demo-flow-mission-change-20261116.md    # 任务变更（发射窗口提前）传导链
│   ├── demo-flow-config-change-20261116.md     # Ⅰ类技术状态更改对在制飞行件影响
│   ├── demo-flow-qualification-gate-20261116.md # 鉴定件→验收件→飞行件转阶段
│   ├── demo-flow-quality-closure-20261116.md   # 质量问题双五条归零与水平排查
│   ├── demo-flow-part-shortage-20261116.md     # 长周期元器件断供与国产化替代
│   ├── demo-flow-concession-20261116.md        # 来料超差让步接收与批次反查
│   └── demo-flow-refix-rework-20261116.md      # 飞行件返厂排故与加改装回写
├── systems/                            # 周边管理系统
│   ├── wms-overview-20260906.md         # WMS 仓储管理
│   ├── srm-overview-20260906.md         # SRM 供应商关系
│   ├── aps-overview-20260906.md         # APS 高级计划排程
│   └── qms-overview-20260906.md         # QMS 质量管理体系
├── products/                           # 产品方案与对比
│   ├── product-comparison-20260906.md   # 主流产品方案对比（简表）
│   ├── mes-vendors-guide-20260913.md    # 主流 MES 软件使用指南（特点/手册/优缺点）
│   └── bom-plm-vendors-guide-20260913.md # 主流 BOM/PLM 软件使用指南（特点/手册/优缺点）
├── resources/                          # 开源项目与标准参考
│   └── resources-opensource-20260906.md # 开源项目汇总 + ISA-95 标准 + 参考链接
└── concepts/                           # 概念+流程+Java实现综合文档
    ├── routing-management-20260906.md    # 工艺路线与 BOP 管理
    ├── document-management-20260906.md   # 文档管理
    ├── bom-service-impl-20260906.md      # BOM 管理服务实现
    ├── item-master-20260906.md           # 物料主数据管理
    ├── work-order-impl-20260906.md       # 工单管理与派工
    ├── inventory-ledger-20260906.md       # 库存事务与账本
    ├── equipment-tpm-20260906.md          # 设备管理与 TPM
    ├── rework-scrap-20260906.md            # 返工返修与报废
    └── cost-accounting-20260906.md         # 生产成本核算
```

## 文件命名规范

`{module}-{content}-{date}.md`，例如 `mes-overview-20260816.md`。

## 阅读建议

1. 新人入门：先读各模块的 `overview`，再读 `modules`，最后读 `workflow`。
2. 架构选型：重点看 `integration/integration-architecture` + `tech/tech-framework`。
3. 厂商选型：看 `products/` 下两份软件使用指南（MES、BOM/PLM 的特点/手册/优缺点）。
4. 业务对接：参考各模块的 `workflow` 文档。
5. 技术实现：参考 `tech/` 目录下各实现思路文档。
6. 想看懂"业务跑起来数据怎么变"：直接读 `demos/`，先读贯穿样例再读单篇推演。

## 维护说明

- 知识更新时新增文件，不覆盖历史文件，便于追溯演进。
- 重大概念变更在文件头部加 `> 更新说明` 区块。
