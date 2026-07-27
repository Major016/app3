# AI客服文本坐席流程引擎评测方案

> 面向 textengine 客服流程引擎（cs-flow）的场景化端到端评测方案。
> 基于 agent-eval 评测平台扩展实现。

## 文档导航

| 文档 | 内容 |
|---|---|
| [01-overview](./01-overview.md) | 概述、目标、整体架构、设计原则 |
| [02-case-generation](./02-case-generation.md) | YAML 解析、路径规划、反向求解、用例生成 |
| [03-scenario-and-execution](./03-scenario-and-execution.md) | 场景写入、并发执行、限流、隔离 |
| [04-validation-and-rca](./04-validation-and-rca.md) | 节点级校验、LLM-as-judge、失败根因定位 |
| [05-metrics-and-robustness](./05-metrics-and-robustness.md) | 指标体系、合格线、鲁棒性测试、对抗测试 |
| [06-roadmap](./06-roadmap.md) | 前置依赖、分阶段实施、风险与权衡 |
| [07-agenteval-integration](./07-agenteval-integration.md) | AgentEval 集成方案、字段映射、最小侵入改造 |
| [08-agenteval-implementation](./08-agenteval-implementation.md) | AgentEval 改造详细设计（DB/后端/前端） |
| [09-user-guide](./09-user-guide.md) | 用户操作指南（用例设计/字段说明/执行/配置） |

## 一句话方案

> **解析流程 YAML 自动生成覆盖所有节点和边的测试用例，配套生成 mock 场景写入 textengine；并发执行用例，用 LLM-as-judge 评测 LLM 节点表现；按"路径分叉点 + 节点类型"自动定位失败根因；输出多层质量指标支撑发布决策。**

## 关键设计决策（已对齐）

| 决策项 | 选择 |
|---|---|
| 覆盖策略 | 边覆盖 + 节点测试点覆盖 |
| 反向求解 | 简单等值自动求解，复杂条件标记 NEEDS_REVIEW 跳过 |
| userSay 话术 | LLM-A 自动生成（与被测 LLM-B 用不同模型） |
| 场景写入 | 调 textengine REST API（写 `flow_scenario` 表） |
| Mock 触发 | **uid + flowCode 白名单匹配**（不是 session 参数） |
| 用例:场景:scenarioCode 关系 | 1:1:1 |
| 场景命名规则 | `auto_<flowCode>_case_<seq>` |
| 用例描述生成 | LLM 根据路径生成业务可读描述 |
| LLM 节点评测 | 全部用 LLM-as-judge（裁判模型 ≠ 被测模型） |
| 失败处理 | 不重试，错就是错；用批量执行度量稳定性 |
| uid 隔离 | 每个用例独立 uid，**同时也是 mock 路由 key** |

## 前置依赖

⚠️ 方案落地依赖 textengine 侧 4 项能力（2026-05-22 核查后更新）：

| 依赖 | 当前状态 |
|---|---|
| Mock 拦截层（按 uid 白名单路由） | ✅ 已完成（`ApiServiceCaller.call()`） |
| 节点日志异步写入 | ✅ 已完成 |
| Session 三接口（create/chat/trace）实现 | ❌ stub，仅签名 |
| 白名单批量注册/注销接口 | ❌ 不存在，需新增 |
| `ServiceCallDetail.matchedMockScenario` 字段 | ❌ 缺失，P1 优先级 |

详见 [06-roadmap](./06-roadmap.md) 与 [07-agenteval-integration §7.0](./07-agenteval-integration.md)。
