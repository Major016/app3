# 01 - 概述与架构

## 1.1 背景

textengine 客服流程引擎（cs-flow）支持可视化流程编排，包含 9 类节点（start / reply / judgement / callApi / fillSlot / subFlow / return / transferToHuman / escalate）和 3 类边（direct / condition / userSay）。

其中 3 类节点涉及 LLM 调用：
- **reply**（LLM 模式）：①生成动态回复话术；②续执行时做用户意图分类（结果写入 `edgeTakenTo`，驱动后续 userSay 边选择）
- **callApi**（collect 模式）：LLM 从用户输入提取 API 参数（复用 `ParamCollectHelper`）
- **fillSlot**：LLM 从用户输入提取槽位值（复用 `ParamCollectHelper`）

> 注：userSay 边本身**不调 LLM**，EdgeRouter 仅按 reply 节点已写入的分类结果做字面匹配（EXACT/CONTAINS）。意图分类的 LLM 调用在 reply 节点内完成。

语音坐席已有 agent-eval 评测系统，但 AI 文本机器人涉及多轮对话、流程引擎、知识库，需要新的评测方案。本方案聚焦**流程引擎**的场景化端到端评测。

## 1.2 测试目标

| 层面 | 目标 |
|---|---|
| 功能正确性 | 流程引擎逻辑正确，路径/变量/状态机按预期工作 |
| LLM 质量 | 意图分类、参数提取、回复生成等 LLM 能力达标 |
| 业务交付 | 流程完成率、转人工率等业务指标可度量 |
| 鲁棒性 | 非标准用户输入下引擎仍能稳定工作 |

## 1.3 测试范围

### 在范围内

- textengine cs-flow 流程引擎的端到端功能测试
- 流程引擎中 LLM 节点的质量评测
- 意图识别 / 参数提取 / 回复生成的鲁棒性测试
- 基于 agent-eval 平台的自动化执行

### 不在范围内

- 知识库（KNOWLEDGE_RULE 类型机器人）测试
- 语音坐席评测（已有 agent-eval 覆盖）
- textengine 单元测试 / 集成测试（研发侧负责）
- 压力测试 / 性能测试

## 1.4 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│  Test Plan Generator (Python)                                │
│  ├─ FlowYamlParser:  加载主流程 + 子流程 YAML                 │
│  ├─ GraphBuilder:    构建 FlowGraph (物理展开 subFlow)         │
│  ├─ PathPlanner:     边覆盖算法 (贪心 DFS)                    │
│  ├─ NegativePlanner: 负向用例追加                              │
│  ├─ ConstraintSolver: vendorParams + mocks 反向求解            │
│  ├─ UtteranceGenerator: LLM-A 生成 userSay 话术              │
│  └─ CaseEmitter:                                            │
│      ├─ 生成 scenario YAML → POST /flows/{code}/scenario     │
│      └─ 生成 agent-eval 用例 → 写入 eval_test_case            │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│  Test Runner (agent-eval 扩展)                               │
│  ├─ SessionManager:  创建/对话/关闭 textengine 会话            │
│  ├─ TraceCollector:  拉取节点执行轨迹                          │
│  ├─ ValidatorRegistry: 默认流程评测校验器                       │
│  │   ├─ 字面比对校验器 (条件/变量/路径)                        │
│  │   └─ LLM-as-judge 校验器 (意图/提取/回复)                  │
│  ├─ FailureClassifier: 失败根因自动分类                        │
│  ├─ RobustnessMutator: 鲁棒性变体生成与执行                    │
│  └─ ReportGenerator: 多层指标报告                             │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│  textengine (被测系统)                                        │
│  ├─ POST /flow-sessions            创建会话 (带 scenarioCode)  │
│  ├─ POST /flow-sessions/{id}/chat  多轮对话                    │
│  ├─ GET  /flow-sessions/{id}/trace 拉取执行轨迹                │
│  └─ POST /flows/{code}/scenario    写入测试场景                │
└─────────────────────────────────────────────────────────────┘
```

## 1.5 核心设计原则

### 原则 1：诚实报告

测试工具的职责是诚实报告事实，不是让数字好看。

- 不重试：一次失败就是失败，不通过重试掩盖问题
- 不妥协：LLM 抖动就是质量问题，需要算法侧改进而非测试侧容忍
- 稳定性度量用"批量独立执行统计准确率"，不是"重试到成功"

### 原则 2：用 LLM 测 LLM

测试 AI 文本机器人 = 用 LLM 测 LLM。

- LLM-A（生成话术）→ 模拟真实用户
- LLM-B（被测，textengine 内部）→ 实际服务
- LLM-C（裁判）→ 质量评估

所有 LLM 参与的环节都用 LLM-as-judge 评测。纯引擎逻辑用字面比对。

**LLM-A 和 LLM-B 必须用不同模型**，避免同模型"自己骗自己"。

### 原则 3：1:1:1 隔离

每个用例 = 1 条路径 = 1 个独立 scenario = 1 个独立 session。

- 用例间完全隔离（uid 不同、session 不同、scenario 不同）
- 失败用例可独立重跑
- 并发执行安全

### 原则 4：自动化优先，人工兜底

- 简单条件：自动反向求解
- 复杂条件：标记 NEEDS_REVIEW，本轮跳过，人工补充
- 生成 + 审核：自动生成的数据必须真实可靠，不能为追求覆盖率而降低质量
