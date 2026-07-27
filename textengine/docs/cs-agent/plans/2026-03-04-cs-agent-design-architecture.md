# 智能客服多轮对话 Agent - 架构设计

**项目**: textengine-agent-cs
**日期**: 2026-03-04

## 1. 整体架构

### 1.1 架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                        外部调用方                                  │
│                    (Web/App/其他系统)                             │
└────────────────────────┬────────────────────────────────────────┘
                         │
                         │ HTTP Request
                         │ {sessionId, message}
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                   CsAgentRobotExecutor                           │
│                   (ReAct 循环控制器)                              │
│                                                                   │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  1. 加载会话状态 (Redis)                                  │   │
│  │  2. 构建 System Prompt (动态)                             │   │
│  │  3. 执行 ReAct 循环                                       │   │
│  │     - LLM 推理                                            │   │
│  │     - Tool Calling 解析                                   │   │
│  │     - 工具执行                                            │   │
│  │     - 结果反馈                                            │   │
│  │  4. 保存会话状态                                          │   │
│  │  5. 发布持久化事件                                        │   │
│  └─────────────────────────────────────────────────────────┘   │
└───┬─────────┬─────────┬─────────┬─────────┬─────────┬─────────┘
    │         │         │         │         │         │
    │         │         │         │         │         │
    ▼         ▼         ▼         ▼         ▼         ▼
┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐
│Session │ │Prompt  │ │Tool    │ │Agent   │ │LLM     │ │Event   │
│State   │ │Loader  │ │Registry│ │Skill   │ │Client  │ │Publisher│
│Manager │ │        │ │        │ │Service │ │        │ │        │
└───┬────┘ └────────┘ └───┬────┘ └───┬────┘ └────────┘ └───┬────┘
    │                      │          │                      │
    ▼                      ▼          ▼                      ▼
┌────────┐           ┌────────┐ ┌────────┐           ┌────────┐
│ Redis  │           │ Spring │ │Knowledge│           │ MySQL  │
│        │           │ Context│ │  Base  │           │        │
│ - level│           │        │ │  API   │           │ - conv │
│ - skill│           │ - tools│ │        │           │ - logs │
└────────┘           └────────┘ └────────┘           └────────┘
```

### 1.2 核心组件说明

#### 1.2.1 CsAgentRobotExecutor

**职责**：
- ReAct 循环的主控制器
- 协调各个组件完成多轮对话
- 处理控制流决策（升级、转人工、超出范围）

**关键方法**：
```java
public class CsAgentRobotExecutor {
    // 主入口：执行多轮对话
    public AgentResponse execute(AgentRequest request);

    // ReAct 循环核心逻辑
    private AgentResponse executeReActLoop(
        String sessionId,
        String userMessage,
        AgentLevel level
    );

    // 构建 System Prompt
    private String buildSystemPrompt(
        AgentLevel level,
        String currentSkill
    );

    // 处理 LLM 响应
    private LoopResult handleLlmResponse(
        AiMessage aiMessage,
        AgentContext context
    );

    // 执行工具调用
    private List<ToolExecutionResultMessage> executeTools(
        List<ToolExecutionRequest> toolRequests,
        AgentContext context
    );
}
```

#### 1.2.2 SessionStateManager

**职责**：
- 管理会话状态（Redis）
- 提供状态读写接口
- 处理状态过期

**关键方法**：
```java
@Component
public class SessionStateManager {
    // 获取当前能力级别
    public AgentLevel getLevel(String sessionId);

    // 设置能力级别
    public void setLevel(String sessionId, AgentLevel level);

    // 获取当前 SKILL
    public String getCurrentSkill(String sessionId);

    // 设置当前 SKILL
    public void setCurrentSkill(String sessionId, String skillName);

    // 清除当前 SKILL
    public void clearCurrentSkill(String sessionId);

    // 刷新会话 TTL
    public void refreshSession(String sessionId);
}
```

**Redis 数据结构**：
```
Key: cs:agent:session:{sessionId}
Value: Hash
  - level: "L1" | "L2"
  - current_skill: "skill_name" | null
  - created_at: timestamp
  - updated_at: timestamp
TTL: 30 minutes
```

#### 1.2.3 ToolRegistry

**职责**：
- 启动时扫描并注册所有工具
- 缓存 ToolSpecification 和执行方法
- 根据 SKILL 过滤可用工具
- 执行工具调用

**关键方法**：
```java
@Component
public class ToolRegistry {
    // 启动时注册所有工具
    @PostConstruct
    public void registerTools();

    // 获取所有工具规范
    public List<ToolSpecification> getAllToolSpecs();

    // 根据 SKILL 过滤工具
    public List<ToolSpecification> filterToolsBySkill(String skillName);

    // 执行工具调用
    public String executeTool(ToolExecutionRequest request);

    // 判断是否为控制流工具
    public boolean isControlFlowTool(String toolName);
}
```

**工具注册流程**：
```
1. 扫描所有 @Tool 注解的方法
2. 使用 ToolSpecifications.toolSpecificationsFrom() 生成规范
3. 缓存到 Map<String, ToolSpecification>
4. 缓存执行方法到 Map<String, Method>
5. 缓存 Bean 实例到 Map<String, Object>
```

#### 1.2.4 PromptLoader

**职责**：
- 从 classpath 加载 Prompt 文档
- 缓存 Prompt 内容
- 支持 Prompt 模板变量替换

**关键方法**：
```java
@Component
public class PromptLoader {
    // 加载 Prompt 文档
    public String load(String fileName);

    // 加载并替换变量
    public String loadWithVariables(
        String fileName,
        Map<String, String> variables
    );

    // 启动时预加载
    @PostConstruct
    public void preload();
}
```

**Prompt 文件结构**：
```
src/main/resources/agent/prompts/
├── l1_system.md          # L1 System Prompt
├── l2_system.md          # L2 System Prompt
├── skill_router.md       # SKILL 路由规则
└── rules.md              # 通用业务规则
```

#### 1.2.5 AgentSkillService

**职责**：
- 调用知识库 API 获取 SKILL
- 缓存 SKILL 内容
- 提供 SKILL 查询接口

**关键方法**：
```java
@Service
public class AgentSkillService {
    // 获取 SKILL 详情
    @Cacheable(value = "skill-detail", key = "#skillName")
    public SkillDetailResponse getSkillDetail(String skillName);

    // 获取 SKILL 列表
    @Cacheable(value = "skill-list", key = "#tenant")
    public List<SkillMetaResponse> listSkills(String tenant);

    // 清除 SKILL 缓存
    @CacheEvict(value = "skill-detail", key = "#skillName")
    public void evictSkillCache(String skillName);
}
```

#### 1.2.6 ConversationPersistenceListener

**职责**：
- 监听持久化事件
- 异步写入数据库
- 处理持久化失败

**关键方法**：
```java
@Component
public class ConversationPersistenceListener {
    // 处理对话消息事件
    @Async("conversationPersistenceExecutor")
    @EventListener
    public void handleConversationMessage(ConversationMessageEvent event);

    // 处理工具执行事件
    @Async("conversationPersistenceExecutor")
    @EventListener
    public void handleToolExecution(ToolExecutionEvent event);
}
```

## 2. 数据流

### 2.1 正常对话流程

```
1. 用户发送消息
   ↓
2. CsAgentRobotExecutor 接收请求
   ↓
3. SessionStateManager 加载会话状态 (Redis)
   - 当前 level (L1/L2)
   - 当前 SKILL (如果有)
   ↓
4. PromptLoader 加载 System Prompt
   - 根据 level 选择 l1_system.md 或 l2_system.md
   - 如果有 current_skill，注入 SKILL 内容
   ↓
5. 进入 ReAct 循环
   ├─ 5.1 调用 LLM (ChatModel.generate)
   │   - 输入: System Prompt + ChatMemory + 用户消息
   │   - 输出: AiMessage (可能包含 tool_calls)
   │   ↓
   ├─ 5.2 解析 LLM 响应
   │   ├─ 无 tool_calls → final answer → 结束循环
   │   └─ 有 tool_calls → 继续
   │       ↓
   ├─ 5.3 执行工具调用
   │   ├─ 控制流工具 (upgrade_to_l2, to_human, out_of_scope)
   │   │   → 更新状态 → 结束循环
   │   ├─ i_set_skill_tool
   │   │   → 加载 SKILL → 更新 Redis → 继续循环
   │   └─ 业务工具 (queryUser, cancelOrder, etc.)
   │       → 调用 Feign Client → 返回结果
   │       ↓
   ├─ 5.4 构建 ToolExecutionResultMessage
   │   ↓
   └─ 5.5 判断是否继续循环
       ├─ 达到 max_loops → 强制输出答案 → 结束
       └─ 未达到 → 回到 5.1
   ↓
6. 保存会话状态 (Redis)
   - 更新 level (如果升级)
   - 更新 current_skill (如果加载或清除)
   - 刷新 TTL
   ↓
7. 保存 ChatMemory
   - 用户消息
   - 最终 AI 回复
   ↓
8. 发布持久化事件
   - ConversationMessageEvent (异步写入 MySQL)
   - ToolExecutionEvent (异步写入 MySQL)
   ↓
9. 返回响应给用户
```

### 2.2 SKILL 加载流程

```
1. LLM 决定调用 i_set_skill_tool
   - 参数: {skillName: "退款流程"}
   ↓
2. ToolRegistry 执行 i_set_skill_tool
   ↓
3. AgentSkillService.getSkillDetail("退款流程")
   ├─ 检查缓存 (Redis)
   │   ├─ 命中 → 返回缓存内容
   │   └─ 未命中 → 继续
   ↓
   └─ 调用知识库 API
       - SkillFeignClient.getSkillDetail()
       ↓
       返回 SkillDetailResponse
       - skillName: "退款流程"
       - skillDesc: "处理用户退款相关问题"
       - tools: ["refundApply", "refundQuery", "refundCancel"]
       - content: "# 退款流程\n\n## 业务规则\n..."
       ↓
       缓存到 Redis (TTL: 1小时)
   ↓
4. SessionStateManager.setCurrentSkill(sessionId, "退款流程")
   - 写入 Redis
   ↓
5. 返回工具执行结果
   - "已加载退款流程 SKILL"
   ↓
6. 下一次循环时
   - buildSystemPrompt() 会注入 SKILL 内容
   - filterToolsBySkill() 会过滤工具列表
```

### 2.3 L1 升级到 L2 流程

```
1. L1 Agent 判断问题超出能力范围
   ↓
2. LLM 调用 upgrade_to_l2 工具
   - 参数: {reason: "问题复杂度超出L1能力", summary: "用户咨询..."}
   ↓
3. ToolRegistry 识别为控制流工具
   ↓
4. SessionStateManager.setLevel(sessionId, AgentLevel.L2)
   - 更新 Redis
   ↓
5. 返回控制流结果
   - type: "UPGRADE"
   - message: "已升级到 L2"
   ↓
6. CsAgentRobotExecutor 结束当前循环
   ↓
7. 下一次用户消息到来时
   - 以 L2 能力运行
   - 使用 l2_system.md
   - max_loops = 10
```

## 3. 组件交互时序图

### 3.1 正常对话时序

```
User -> Executor: execute(request)
Executor -> StateManager: getLevel(sessionId)
StateManager -> Redis: HGET cs:agent:session:{sessionId} level
Redis --> StateManager: "L1"
StateManager --> Executor: AgentLevel.L1

Executor -> StateManager: getCurrentSkill(sessionId)
StateManager -> Redis: HGET cs:agent:session:{sessionId} current_skill
Redis --> StateManager: null
StateManager --> Executor: null

Executor -> PromptLoader: load("l1_system.md")
PromptLoader --> Executor: System Prompt

loop ReAct Loop (max 5 times for L1)
    Executor -> LLM: generate(messages, tools)
    LLM --> Executor: AiMessage with tool_calls

    Executor -> ToolRegistry: executeTool(request)
    ToolRegistry -> FeignClient: call API
    FeignClient --> ToolRegistry: result
    ToolRegistry --> Executor: ToolExecutionResultMessage
end

Executor -> StateManager: refreshSession(sessionId)
StateManager -> Redis: EXPIRE cs:agent:session:{sessionId} 1800

Executor -> EventPublisher: publish(ConversationMessageEvent)
EventPublisher -> Listener: handleConversationMessage (async)
Listener -> MySQL: INSERT INTO conversation_history

Executor --> User: AgentResponse
```

## 4. 错误处理架构

### 4.1 错误分类

| 错误类型 | 处理策略 | 影响范围 |
|---------|---------|---------|
| **LLM 调用失败** | Spring Retry 重试 1 次 | 当前循环 |
| **Tool 调用失败** | Feign Retryer 重试 1 次 | 当前工具 |
| **SKILL 加载失败** | 降级到无 SKILL 模式 | 当前会话 |
| **Redis 连接失败** | 使用默认状态 (L1, no SKILL) | 当前请求 |
| **MySQL 写入失败** | 记录日志，不影响主流程 | 持久化 |

### 4.2 降级策略

```
1. SKILL 加载失败
   → 记录日志
   → 继续执行，但不注入 SKILL 内容
   → 不过滤工具列表

2. Redis 连接失败
   → 记录日志
   → 使用默认状态 (L1, no SKILL)
   → 本次请求正常执行
   → 不保存状态

3. LLM 调用失败（重试后仍失败）
   → 返回友好错误消息
   → "抱歉，我暂时无法处理您的请求，请稍后再试"

4. Tool 调用失败（重试后仍失败）
   → 将错误信息反馈给 LLM
   → LLM 决定如何处理（重试、换工具、转人工）
```

## 5. 扩展性设计

### 5.1 新增工具

```java
@Component
public class NewBusinessTool {
    @Tool("查询新业务数据")
    public String queryNewBusiness(
        @P("用户ID") String userId,
        @P("查询类型") String type
    ) {
        // 实现逻辑
        return result;
    }
}
```

- 添加 @Tool 注解
- ToolRegistry 自动扫描并注册
- 无需修改其他代码

### 5.2 新增 SKILL

- 在知识库系统中创建新 SKILL
- 定义 SKILL 内容和可用工具列表
- Agent 自动通过 i_set_skill_tool 加载

### 5.3 新增能力级别

如果未来需要 L3、L4 等更多级别：

```java
public enum AgentLevel {
    L1(5, "l1_system.md"),
    L2(10, "l2_system.md"),
    L3(15, "l3_system.md");  // 新增

    private final int maxLoops;
    private final String promptFile;
}
```

- 添加枚举值
- 添加对应的 System Prompt 文件
- 添加升级工具（upgrade_to_l3）
- 无需修改核心逻辑

## 6. 安全性设计

### 6.1 输入验证

- sessionId 格式验证
- 消息长度限制（最大 4000 字符）
- 敏感词过滤

### 6.2 权限控制

- 工具调用权限检查
- SKILL 访问权限控制
- 租户隔离

### 6.3 数据安全

- Redis 数据加密存储
- MySQL 敏感字段加密
- 日志脱敏处理

## 7. 监控与可观测性

### 7.1 关键指标

- 对话成功率
- 平均响应时间
- LLM 调用次数
- Tool 调用成功率
- SKILL 命中率
- L1 → L2 升级率

### 7.2 日志记录

- 每次 LLM 调用（请求/响应）
- 每次 Tool 调用（参数/结果）
- 每次状态变更（level/skill）
- 每次错误发生（堆栈/上下文）

### 7.3 链路追踪

- 使用 traceId 串联整个请求链路
- 记录每个组件的执行时间
- 支持分布式追踪（如果跨服务）
