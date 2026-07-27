# 智能客服多轮对话 Agent 设计文档 - 总览

**项目**: textengine-agent-cs
**日期**: 2026-03-04
**状态**: 设计阶段
**需求编号**: REQ-33909

## 1. 设计目标

设计并实现一个智能客服多轮对话 Agent 系统，具备以下核心能力：

1. **双层能力架构**：L1（基础能力）和 L2（高级能力）动态切换
2. **SKILL 动态加载**：根据用户问题动态加载专业领域知识
3. **ReAct 循环控制**：基于 Reasoning and Acting 模式的多轮对话
4. **状态持久化**：会话状态、对话历史、工具执行日志的完整记录
5. **高性能**：通过缓存和异步处理优化响应速度

## 2. 核心设计原则

### 2.1 单 Agent 双能力架构

- **不是两个独立的 Agent**，而是一个 Agent 具备两种能力级别
- 新会话默认以 L1 运行，根据需要升级到 L2
- 升级后整个会话期间保持 L2，直到超出处理能力或转人工
- L1 和 L2 使用不同的 System Prompt 和 max_loops 配置

### 2.2 手动 ReAct 循环实现

- **不使用 Langchain4j 的 AiServices**，因为其无法支持动态工具加载
- 使用 Langchain4j 底层 API 手动实现 ReAct 循环
- 每次循环：LLM 推理 → Tool Calling → 工具执行 → 结果反馈
- 循环终止条件：
  - LLM 返回 final answer（无 tool_calls）
  - 达到 max_loops 限制（强制要求 LLM 输出答案）
  - 调用控制流工具（upgrade_to_l2, to_human, out_of_scope）

### 2.3 SKILL 动态加载机制

- **i_set_skill_tool**：调用知识库 API 获取 SKILL 内容，注入到 System Prompt
- **SKILL 内容**：包含专业领域知识、业务规则、可用工具列表
- **工具过滤**：根据 SKILL 的 tools 列表动态过滤可用工具
- **SKILL 清除**：通过文本标记 `###SKILL_COMPLETE###` 触发清除

### 2.4 状态管理策略

- **Redis 短期记忆**：
  - 当前能力级别（L1/L2）
  - 当前加载的 SKILL 名称
  - TTL: 30 分钟

- **MySQL 长期存储**：
  - 对话历史（conversation_history 表）
  - 工具执行日志（tool_execution_log 表）
  - 异步持久化，不阻塞主流程

- **ChatMemory 管理**：
  - 仅保存用户消息和最终 AI 回复
  - System Prompt 不保存（每次动态生成）
  - 工具执行过程不保存到 ChatMemory（但记录到数据库）

## 3. 架构组件概览

### 3.1 核心组件

| 组件 | 职责 | 实现方式 |
|------|------|---------|
| **CsAgentRobotExecutor** | ReAct 循环控制器 | 手动实现 ReAct 循环 |
| **SessionStateManager** | 会话状态管理 | Redis 存储 level 和 current SKILL |
| **ToolRegistry** | 工具注册与执行 | 启动时扫描 @Tool 注解，缓存 ToolSpecification |
| **PromptLoader** | Prompt 文档加载 | 从 classpath 加载 .md 文件并缓存 |
| **AgentSkillService** | SKILL 管理服务 | 调用知识库 API，缓存 SKILL 内容 |
| **ConversationPersistenceListener** | 异步持久化监听器 | 监听事件，异步写入数据库 |

### 3.2 工具分类

| 工具类型 | 工具名称 | 用途 |
|---------|---------|------|
| **控制流工具** | upgrade_to_l2 | L1 升级到 L2 |
| | to_human | 转人工客服 |
| | out_of_scope | 超出处理范围 |
| **SKILL 工具** | i_set_skill_tool | 加载专业领域 SKILL |
| **业务工具** | queryUser | 查询用户信息 |
| | cancelOrder | 取消订单 |
| | refundApply | 申请退款 |
| | ... | 其他业务 API |

### 3.3 Prompt 文档结构

```
src/main/resources/agent/prompts/
├── l1_system.md          # L1 能力的 System Prompt
├── l2_system.md          # L2 能力的 System Prompt
├── skill_router.md       # SKILL 路由规则
└── rules.md              # 通用业务规则
```

## 4. 关键设计决策

### 4.1 Prompt 加载方式

**决策**：使用 classpath 资源路径（Option A）

**理由**：
- 与代码一起打包，部署简单
- 支持 Spring 的 ResourceLoader 机制
- 便于版本控制和回滚

### 4.2 L1/L2 切换机制

**决策**：单 Agent 内部升级能力（Option B）

**理由**：
- 避免两个 Agent 实例的状态同步问题
- 简化架构，降低复杂度
- 升级过程对用户透明

### 4.3 控制流实现方式

**决策**：Tool Calling 方式（Option A）

**理由**：
- 符合 OpenAI 规范，LLM 原生支持
- 可以在 tool 参数中携带摘要信息
- 可以与其他业务工具并行调用

### 4.4 SKILL 清除信号

**决策**：文本标记方式（Option C）

**理由**：
- 不增加额外的 LLM 调用
- 可以在 final answer 中同时输出标记
- 有 fallback 机制（超时自动清除）

### 4.5 ReAct 循环控制

**决策**：动态修改 System Prompt（Option B）

**理由**：
- 在最后一次循环时，在 System Prompt 中添加强制输出指令
- 不需要修改 LLM 参数（如 temperature）
- 更符合 Prompt Engineering 最佳实践

### 4.6 错误处理策略

**决策**：分层重试机制

- **Tool 调用失败**：使用 Feign Retryer，重试 1 次
- **LLM 调用失败**：使用 Spring Retry @Retryable，重试 1 次
- **SKILL 加载失败**：降级到无 SKILL 模式，记录日志

### 4.7 ChatMemory 管理

**决策**：精简保存策略

- **保存内容**：用户消息 + 最终 AI 回复
- **不保存内容**：System Prompt（动态生成）、工具执行过程（记录到数据库）
- **保存时机**：请求结束后一次性保存
- **持久化**：异步写入 MySQL，不阻塞主流程

## 5. 相关文档

- [架构设计详细文档](2026-03-04-cs-agent-design-architecture.md)
- [ReAct 循环实现详细文档](2026-03-04-cs-agent-design-react-loop.md)
- [状态管理详细文档](2026-03-04-cs-agent-design-state-management.md)
- [数据库设计详细文档](2026-03-04-cs-agent-design-database.md)
- [配置规范详细文档](2026-03-04-cs-agent-design-configuration.md)
- [性能优化详细文档](./2026-03-04-cs-agent-design-performance.md)
- [实现计划详细文档](2026-03-04-cs-agent-design-implementation-plan.md)

## 6. 下一步行动

1. ✅ 完成设计文档编写
2. ⏳ 与团队评审设计方案
3. ⏳ 开始实现核心组件
4. ⏳ 编写单元测试
5. ⏳ 集成测试验证
