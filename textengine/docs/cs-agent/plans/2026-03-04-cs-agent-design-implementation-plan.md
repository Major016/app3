# 智能客服多轮对话 Agent - 实现计划

**项目**: textengine-agent-cs
**日期**: 2026-03-04
**预计工期**: 10 个工作日

## 1. 实现阶段划分

### 阶段 1：基础设施搭建（2 天）

**目标**：完成配置、数据库、基础组件

**任务清单**：
- [ ] 创建数据库表（conversation_history, tool_execution_log, agent_session）
- [ ] 创建配置类（CsAgentProperties 及其嵌套类）
- [ ] 创建实体类（ConversationHistory, ToolExecutionLog, AgentSession）
- [ ] 创建 Mapper 接口（ConversationHistoryMapper, ToolExecutionLogMapper, AgentSessionMapper）
- [ ] 配置 Redis 连接
- [ ] 配置异步线程池
- [ ] 编写配置验证器

**验收标准**：
- 数据库表创建成功
- 配置类能正确加载配置
- Redis 连接正常
- 异步线程池正常工作

---

### 阶段 2：状态管理组件（2 天）

**目标**：实现会话状态管理和 ChatMemory 管理

**任务清单**：
- [ ] 实现 SessionStateManager
  - [ ] getLevel()
  - [ ] setLevel()
  - [ ] getCurrentSkill()
  - [ ] setCurrentSkill()
  - [ ] clearCurrentSkill()
  - [ ] refreshSession()
  - [ ] initSession()
- [ ] 实现 ChatMemoryStore
  - [ ] getMessages()
  - [ ] addMessage()
  - [ ] addMessages()
  - [ ] clearMessages()
- [ ] 实现 SessionLockManager（分布式锁）
- [ ] 编写单元测试

**验收标准**：
- SessionStateManager 能正确读写 Redis
- ChatMemoryStore 能正确管理历史消息
- 分布式锁能正确工作
- 单元测试覆盖率 > 80%

---

### 阶段 3：Prompt 和 SKILL 管理（1.5 天）

**目标**：实现 Prompt 加载和 SKILL 管理

**任务清单**：
- [ ] 创建 Prompt 文档
  - [ ] l1_system.md
  - [ ] l2_system.md
  - [ ] skill_router.md
  - [ ] rules.md
- [ ] 实现 PromptLoader
  - [ ] load()
  - [ ] loadWithVariables()
  - [ ] preload()
- [ ] 实现 AgentSkillService（已有，需增强）
  - [ ] 添加缓存注解
  - [ ] 添加降级逻辑
- [ ] 编写单元测试

**验收标准**：
- Prompt 文档能正确加载
- SKILL 能正确从知识库获取
- 缓存机制正常工作
- 单元测试覆盖率 > 80%

---

### 阶段 4：工具注册与执行（2 天）

**目标**：实现工具注册、过滤、执行

**任务清单**：
- [ ] 实现 ToolRegistry
  - [ ] registerTools()（启动时扫描）
  - [ ] getAllToolSpecs()
  - [ ] filterToolsBySkill()
  - [ ] executeTool()
  - [ ] isControlFlowTool()
- [ ] 实现控制流工具
  - [ ] upgrade_to_l2
  - [ ] to_human
  - [ ] out_of_scope
- [ ] 实现 i_set_skill_tool
- [ ] 配置 Feign Retryer
- [ ] 编写单元测试

**验收标准**：
- 工具能正确注册和缓存
- 工具能根据 SKILL 正确过滤
- 工具能正确执行并返回结果
- 控制流工具能正确处理
- 单元测试覆盖率 > 80%

---

### 阶段 5：ReAct 循环核心实现（2.5 天）

**目标**：实现 ReAct 循环的核心逻辑

**任务清单**：
- [ ] 重构 CsAgentRobotExecutor
  - [ ] execute()（主入口）
  - [ ] executeReActLoop()（核心循环）
  - [ ] initContext()
  - [ ] buildInitialMessages()
  - [ ] buildSystemPrompt()
  - [ ] callLlm()（带重试）
  - [ ] handleLlmResponse()
  - [ ] handleControlFlowTool()
  - [ ] executeTools()
  - [ ] checkAndClearSkill()
  - [ ] forceAnswerInSystemPrompt()
  - [ ] buildResponse()
- [ ] 实现 AgentContext 数据结构
- [ ] 实现 LoopResult 数据结构
- [ ] 配置 Spring Retry
- [ ] 编写单元测试

**验收标准**：
- ReAct 循环能正确执行
- 能正确处理 LLM 响应和工具调用
- 能正确处理控制流（升级、转人工、超出范围）
- 能正确检测和清除 SKILL
- 达到最大循环次数时能强制输出答案
- 单元测试覆盖率 > 80%

---

### 阶段 6：异步持久化（1 天）

**目标**：实现异步持久化机制

**任务清单**：
- [ ] 创建事件类
  - [ ] ConversationMessageEvent
  - [ ] ToolExecutionEvent
- [ ] 实现 AgentEventPublisher
  - [ ] publishConversationMessage()
  - [ ] publishToolExecution()
- [ ] 实现 ConversationPersistenceListener
  - [ ] handleConversationMessage()
  - [ ] handleToolExecution()
- [ ] 在 CsAgentRobotExecutor 中集成事件发布
- [ ] 编写单元测试

**验收标准**：
- 事件能正确发布
- 监听器能异步处理事件
- 数据能正确写入数据库
- 持久化失败不影响主流程
- 单元测试覆盖率 > 80%

---

### 阶段 7：集成测试与优化（1 天）

**目标**：端到端测试和性能优化

**任务清单**：
- [ ] 编写集成测试
  - [ ] 正常对话流程
  - [ ] SKILL 加载流程
  - [ ] L1 升级到 L2 流程
  - [ ] 达到最大循环次数流程
  - [ ] 转人工流程
  - [ ] 超出范围流程
- [ ] 性能测试
  - [ ] 单次对话响应时间
  - [ ] 并发对话测试
  - [ ] 缓存命中率测试
- [ ] 性能优化
  - [ ] 调整缓存策略
  - [ ] 优化数据库查询
  - [ ] 调整线程池参数
- [ ] 代码审查和重构

**验收标准**：
- 所有集成测试通过
- 单次对话响应时间 < 3 秒
- 并发 100 QPS 无异常
- 缓存命中率 > 80%
- 代码质量符合规范

---

## 2. 详细任务分解

### 2.1 阶段 1 详细任务

#### 任务 1.1：创建数据库表

```sql
-- 执行 SQL 脚本
source docs/plans/2026-03-04-cs-agent-design-database.md

-- 验证表创建
SHOW TABLES;
DESC conversation_history;
DESC tool_execution_log;
DESC agent_session;
```

#### 任务 1.2：创建配置类

```java
// 文件：CsAgentProperties.java
// 参考：docs/plans/2026-03-04-cs-agent-design-configuration.md

@Data
@Component
@ConfigurationProperties(prefix = "cs.agent")
public class CsAgentProperties {
    // 实现所有嵌套配置类
}
```

#### 任务 1.3：创建实体类

```java
// 文件：ConversationHistory.java
// 文件：ToolExecutionLog.java
// 文件：AgentSession.java
// 参考：docs/plans/2026-03-04-cs-agent-design-database.md
```

#### 任务 1.4：创建 Mapper 接口

```java
// 文件：ConversationHistoryMapper.java
// 文件：ToolExecutionLogMapper.java
// 文件：AgentSessionMapper.java
// 参考：docs/plans/2026-03-04-cs-agent-design-database.md
```

#### 任务 1.5：配置 Redis

```properties
# application.properties
spring.redis.host=localhost
spring.redis.port=6379
# ...
```

#### 任务 1.6：配置异步线程池

```java
// 文件：AsyncConfiguration.java
@Configuration
@EnableAsync
public class AsyncConfiguration {
    @Bean("conversationPersistenceExecutor")
    public Executor conversationPersistenceExecutor() {
        // 实现
    }
}
```

#### 任务 1.7：编写配置验证器

```java
// 文件：ConfigValidator.java
@Component
public class ConfigValidator implements InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        // 验证配置
    }
}
```

---

### 2.2 阶段 2 详细任务

#### 任务 2.1：实现 SessionStateManager

```java
// 文件：SessionStateManager.java
// 参考：docs/plans/2026-03-04-cs-agent-design-state-management.md

@Component
public class SessionStateManager {
    // 实现所有方法
}
```

#### 任务 2.2：实现 ChatMemoryStore

```java
// 文件：ChatMemoryStore.java
// 参考：docs/plans/2026-03-04-cs-agent-design-state-management.md

@Component
public class ChatMemoryStore {
    // 实现所有方法
}
```

#### 任务 2.3：实现 SessionLockManager

```java
// 文件：SessionLockManager.java
@Component
public class SessionLockManager {
    public <T> T executeWithLock(String sessionId, Supplier<T> action) {
        // 实现分布式锁
    }
}
```

#### 任务 2.4：编写单元测试

```java
// 文件：SessionStateManagerTest.java
// 文件：ChatMemoryStoreTest.java
// 文件：SessionLockManagerTest.java
```

---

### 2.3 阶段 3 详细任务

#### 任务 3.1：创建 Prompt 文档

```markdown
# 文件：src/main/resources/agent/prompts/l1_system.md
# 文件：src/main/resources/agent/prompts/l2_system.md
# 文件：src/main/resources/agent/prompts/skill_router.md
# 文件：src/main/resources/agent/prompts/rules.md
```

#### 任务 3.2：实现 PromptLoader

```java
// 文件：PromptLoader.java
// 参考：docs/plans/2026-03-04-cs-agent-design-architecture.md

@Component
public class PromptLoader {
    // 实现所有方法
}
```

#### 任务 3.3：增强 AgentSkillService

```java
// 文件：AgentSkillService.java（已存在，需增强）
@Service
public class AgentSkillService {
    @Cacheable(value = "skill-detail", key = "#skillName")
    public SkillDetailResponse getSkillDetail(String skillName) {
        // 添加缓存和降级逻辑
    }
}
```

---

### 2.4 阶段 4 详细任务

#### 任务 4.1：实现 ToolRegistry

```java
// 文件：ToolRegistry.java
// 参考：docs/plans/2026-03-04-cs-agent-design-architecture.md

@Component
public class ToolRegistry {
    // 实现所有方法
}
```

#### 任务 4.2：实现控制流工具

```java
// 文件：ControlFlowTools.java
@Component
public class ControlFlowTools {
    @Tool("升级到 L2")
    public String upgradeToL2(
        @P("升级原因") String reason,
        @P("会话摘要") String summary
    ) {
        // 实现
    }

    @Tool("转人工客服")
    public String toHuman(@P("转人工原因") String reason) {
        // 实现
    }

    @Tool("超出处理范围")
    public String outOfScope(@P("原因") String reason) {
        // 实现
    }
}
```

#### 任务 4.3：实现 i_set_skill_tool

```java
// 文件：SkillTools.java
@Component
public class SkillTools {
    @Tool("加载专业领域知识")
    public String setSkill(@P("SKILL 名称") String skillName) {
        // 实现
    }
}
```

---

### 2.5 阶段 5 详细任务

#### 任务 5.1：重构 CsAgentRobotExecutor

```java
// 文件：CsAgentRobotExecutor.java
// 参考：docs/plans/2026-03-04-cs-agent-design-react-loop.md

@Service
public class CsAgentRobotExecutor {
    // 实现所有方法
}
```

#### 任务 5.2：实现数据结构

```java
// 文件：AgentContext.java
// 文件：LoopResult.java
// 参考：docs/plans/2026-03-04-cs-agent-design-react-loop.md
```

---

### 2.6 阶段 6 详细任务

#### 任务 6.1：创建事件类

```java
// 文件：ConversationMessageEvent.java
// 文件：ToolExecutionEvent.java
// 参考：docs/plans/2026-03-04-cs-agent-design-state-management.md
```

#### 任务 6.2：实现事件发布和监听

```java
// 文件：AgentEventPublisher.java
// 文件：ConversationPersistenceListener.java
// 参考：docs/plans/2026-03-04-cs-agent-design-state-management.md
```

---

## 3. 风险与应对

### 风险 1：Langchain4j API 不稳定

**风险等级**：中

**应对措施**：
- 提前验证 Langchain4j API（已完成）
- 准备降级方案（直接调用 OpenAI API）

### 风险 2：性能不达标

**风险等级**：中

**应对措施**：
- 提前进行性能测试
- 优化缓存策略
- 考虑使用更快的 LLM 模型

### 风险 3：Redis 或 MySQL 故障

**风险等级**：低

**应对措施**：
- 实现降级逻辑
- 使用默认状态继续执行
- 记录日志，后续补偿

### 风险 4：工期延误

**风险等级**：中

**应对措施**：
- 每日站会，及时发现问题
- 优先实现核心功能
- 非核心功能可延后

---

## 4. 里程碑

| 里程碑 | 日期 | 交付物 |
|--------|------|--------|
| M1：基础设施完成 | Day 2 | 数据库、配置、基础组件 |
| M2：状态管理完成 | Day 4 | SessionStateManager, ChatMemoryStore |
| M3：Prompt 和 SKILL 完成 | Day 5.5 | PromptLoader, AgentSkillService |
| M4：工具管理完成 | Day 7.5 | ToolRegistry, 控制流工具 |
| M5：ReAct 循环完成 | Day 10 | CsAgentRobotExecutor 核心逻辑 |
| M6：异步持久化完成 | Day 11 | 事件发布和监听 |
| M7：集成测试完成 | Day 12 | 端到端测试通过 |

---

## 5. 测试策略

### 5.1 单元测试

- 每个组件编写单元测试
- 覆盖率目标：> 80%
- 使用 Mockito 模拟依赖

### 5.2 集成测试

- 测试完整的对话流程
- 测试各种边界情况
- 测试错误处理和降级

### 5.3 性能测试

- 单次对话响应时间
- 并发对话测试
- 缓存命中率测试

### 5.4 压力测试

- 模拟高并发场景
- 测试系统稳定性
- 测试资源使用情况

---

## 6. 部署计划

### 6.1 开发环境

- 本地开发环境
- 使用 Docker Compose 启动依赖服务

### 6.2 测试环境

- 部署到测试服务器
- 使用真实的 Redis 和 MySQL
- 进行集成测试和性能测试

### 6.3 生产环境

- 灰度发布
- 监控关键指标
- 准备回滚方案

---

## 7. 文档计划

### 7.1 技术文档

- [x] 设计文档（已完成）
- [ ] API 文档
- [ ] 部署文档
- [ ] 运维文档

### 7.2 用户文档

- [ ] 使用手册
- [ ] 常见问题 FAQ
- [ ] 故障排查指南

---

## 8. 后续优化

### 8.1 功能优化

- 支持更多能力级别（L3, L4）
- 支持多模态输入（图片、语音）
- 支持流式输出

### 8.2 性能优化

- 使用更快的 LLM 模型
- 优化 Prompt 长度
- 实现工具并行调用

### 8.3 监控优化

- 添加更多监控指标
- 实现实时告警
- 优化日志记录

---

## 9. 团队分工

| 成员 | 职责 | 阶段 |
|------|------|------|
| 开发 A | 基础设施、状态管理 | 阶段 1-2 |
| 开发 B | Prompt、SKILL、工具管理 | 阶段 3-4 |
| 开发 C | ReAct 循环、异步持久化 | 阶段 5-6 |
| 测试 | 单元测试、集成测试 | 全阶段 |
| 架构师 | 技术评审、代码审查 | 全阶段 |

---

## 10. 验收标准

### 10.1 功能验收

- [ ] 支持 L1 和 L2 两种能力级别
- [ ] 支持动态加载 SKILL
- [ ] 支持工具调用
- [ ] 支持控制流（升级、转人工、超出范围）
- [ ] 支持 SKILL 清除
- [ ] 支持会话状态管理
- [ ] 支持对话历史记录
- [ ] 支持异步持久化

### 10.2 性能验收

- [ ] 单次对话响应时间 < 3 秒
- [ ] 并发 100 QPS 无异常
- [ ] 缓存命中率 > 80%
- [ ] 数据库查询时间 < 100ms

### 10.3 质量验收

- [ ] 单元测试覆盖率 > 80%
- [ ] 集成测试全部通过
- [ ] 代码质量符合规范
- [ ] 无严重 Bug

### 10.4 文档验收

- [ ] 设计文档完整
- [ ] API 文档完整
- [ ] 部署文档完整
- [ ] 用户文档完整

---

## 11. 下一步行动

1. **评审设计文档**：与团队评审所有设计文档，确认无遗漏
2. **准备开发环境**：搭建本地开发环境，安装依赖
3. **开始阶段 1**：创建数据库表，搭建基础设施
4. **每日站会**：同步进度，及时发现和解决问题
5. **持续集成**：每完成一个阶段，进行集成测试

---

**设计文档已完成，等待评审和实施！**
