# textengine-agent-cs 模块完整技术文档

## 一、模块定位与职责

### 1.1 核心定位
**客服Agent模块** - 基于 Langchain4j 框架实现的智能客服系统，为还呗提供 ReAct (Reasoning and Acting) 模式的多轮对话AI能力。

### 1.2 在 textengine 体系中的位置
```
textengine-parent/
├── textengine-common/          # 公共模块（域对象、接口定义）
├── textengine-feignclient/     # Feign客户端
├── textengine-agent-cs/        # 👈 客服Agent模块（本模块）
└── textengine/                 # 主应用（调用 Agent）
```

**集成方式**：实现 `RobotExecutor` 接口，注册为 `INNER_AGENT` 类型的机器人执行器

---

## 二、核心架构设计

### 2.1 双层能力架构（L1/L2）

#### L1 - 基础客服（小还）
- **定位**: 处理常规业务咨询/查询/办理
- **Prompt**: `classpath:prompts/l1_system.md`
- **最大循环次数**: 3次（可配置 `cs.agent.l1.max-loops`）
- **模型**: DeepSeek-v3（可配置 `cs.agent.l1.model`）

#### L2 - 专属客服（小呗）
- **定位**: 处理L1升级的复杂业务问题
- **Prompt**: `classpath:prompts/l2_system.md`
- **最大循环次数**: 5次（可配置 `cs.agent.l2.max-loops`）
- **升级触发**: L1调用 `i_escalate_to_l2_tool` 工具

**状态存储**: Redis (`cs:agent:session:{sessionId}:level`)

---

### 2.2 ReAct 循环执行流程

#### 完整执行链路
```
CsAgentRobotExecutor.execute()
  ├─ 1. 分布式锁保护（防止会话并发冲突）
  │   └─ SessionLockManager.executeWithLock()
  │
  ├─ 2. 初始化上下文（AgentContext）
  │   ├─ 加载会话状态（level, activeSkills）- Redis
  │   ├─ 加载对话历史（ChatMemory）- Redis
  │   └─ 加载可用工具（ToolRegistry）
  │
  ├─ 3. 构建初始消息列表
  │   ├─ SystemMessage（基础Prompt + SKILL内容）
  │   ├─ 历史消息（用户+AI+工具调用结果）
  │   └─ 当前用户消息
  │
  └─ 4. ReAct 循环（最多3/5次）
      │
      ├─ 4.1 调用 LLM
      │   ├─ LlmCaller.callLlm()
      │   ├─ 过滤工具列表（SKILL相关 + 控制流）
      │   └─ 发布 LlmTrace 事件（异步持久化）
      │
      ├─ 4.2 处理 LLM 响应
      │   ├─ FlowController.handleLlmResponse()
      │   ├─ 无工具调用 → FINAL_ANSWER（退出循环）
      │   ├─ 控制流工具 → UPGRADE/TO_HUMAN/OUT_OF_SCOPE（退出循环）
      │   └─ 普通工具 → 继续循环
      │
      ├─ 4.3 执行工具
      │   ├─ ToolExecutor.executeTools()（并行执行）
      │   └─ 返回 ToolExecutionResultMessage
      │
      ├─ 4.4 检查 SKILL 变更
      │   ├─ AgentContext.hasSkillsChanged()
      │   └─ 如变更 → 更新 SystemMessage
      │
      └─ 4.5 保存对话历史（异步）
          └─ RedisChatMemoryStore.addMessage()
```

#### 关键代码位置
- **主执行器**: `CsAgentRobotExecutor.java:314` (executeReActLoop方法)
- **LLM调用**: `LlmCaller.java:82` (callLlm方法)
- **流程控制**: `FlowController.java:65` (handleLlmResponse方法)

---

### 2.3 SKILL动态加载机制

#### SKILL是什么？
**专业领域知识包**，包含：
- **SKILL.md**: 核心知识内容
- **References**: 子业务参考文档（可选）
- **Tools**: SKILL专属工具列表

#### 加载流程
```
用户："如何提前还款？"
  ↓
1. LLM识别意图 → 调用 i_set_skill_tool(skillName="提前还款", refNames=[])
  ↓
2. SkillTools.setSkill()
   ├─ SkillManager.getSkillDetail() → 调用 KbCore API
   ├─ 写入 Redis: cs:agent:session:{sessionId}:active_skills
   └─ 更新 AgentContext.activeSkills
  ↓
3. AgentContext.hasSkillsChanged() == true
  ↓
4. 重建 SystemPrompt（基础Prompt + SKILL内容）
  ↓
5. 过滤工具列表（只保留SKILL相关工具 + 控制流工具）
  ↓
6. 下一次LLM调用时，使用新的Prompt和工具列表
```

#### 关键接口
- **元数据列表**: `SkillFeignClient.listSkills()` - 获取所有SKILL及其描述
- **详情获取**: `SkillFeignClient.getSkillDetails()` - 获取SKILL完整内容
- **缓存策略**: Caffeine本地缓存（60分钟TTL）

**代码位置**:
- SKILL工具: `SkillTools.java`
- SKILL管理: `SkillManager.java`
- Prompt构建: `PromptBuilder.java`

---

## 三、核心组件详解

### 3.1 工具系统 (Tool System)

#### 工具分类
```java
// 1. 控制流工具（i_ 前缀）
i_escalate_to_l2_tool    // L1→L2升级
i_to_human_tool          // 转人工
i_out_of_scope_tool      // 超出范围
i_set_skill_tool         // 加载SKILL
i_clear_skill_tool       // 清除SKILL

// 2. 业务工具（分为两类）
// 2.1 查询类工具（r_ 前缀）
r_query_repayment_plan   // 查询还款计划

// 2.2 操作类工具（w_ 前缀）
w_cancel_auto_repay      // 取消自动还款
```

#### 工具注册机制
```java
// 方式1：注解方式（@Tool）
@Component
public class ControlTools {
    @Tool(name = "i_escalate_to_l2_tool", value = "升级到L2专属客服")
    public String escalateToL2(@P("问题摘要") String summary,
                               @P("升级原因") String reason) {
        // 方法体不会被执行，只用于生成 ToolSpecification
        return "CONTROL_FLOW_SIGNAL";
    }
}

// 方式2：动态配置（JSON）
cs.agent.tools.definitions: |
  [{
    "name": "w_cancel_auto_repay",
    "description": "取消自动还款",
    "http": {
      "serviceId": "repay-service",
      "method": "POST",
      "path": "/api/v1/cancel-auto"
    },
    "fixedParams": {"source": "agent"},
    "contextParams": {"uid": "uid"},
    "parameters": [...]
  }]
```

#### 工具执行
```java
// ToolRegistry.executeTool() → 根据 toolType 委托执行
switch (entry.toolType) {
    case ANNOTATION    → AnnoToolCaller.execute()    // 反射调用
    case CONFIGURATION → ConfigToolCaller.execute()  // HTTP请求
}
```

**代码位置**:
- 工具注册: `ToolRegistry.java`
- 注解工具执行: `AnnoToolCaller.java`
- 配置工具执行: `ConfigToolCaller.java`
- 控制流工具: `ControlTools.java`
- SKILL工具: `SkillTools.java`

---

### 3.2 会话状态管理

#### Redis 存储结构
```
cs:agent:session:{sessionId}:level              # AgentLevel (L1/L2)
cs:agent:session:{sessionId}:active_skills      # Map<SkillName, List<RefName>>
cs:agent:session:{sessionId}:user_id            # String
cs:agent:session:{sessionId}:start_time         # LocalDateTime
cs:agent:chat_memory:{sessionId}                # List<ChatMessage>（有序）
cs:agent:skill:{skillName}                      # SkillDetailResponse（缓存）
```

#### 状态管理器
```java
@Component
public class SessionStateManager {
    // 获取/设置能力级别
    AgentLevel getLevel(String sessionId);
    void setLevel(String sessionId, AgentLevel level);

    // 获取/设置激活的SKILL
    Map<String, List<String>> getActiveSkills(String sessionId);
    void setActiveSkills(String sessionId, Map<String, List<String>> skills);

    // 清除会话
    void deleteSession(String sessionId);
}
```

**TTL配置**: 30分钟（`cs.agent.redis.session-ttl-minutes`）

**代码位置**: `SessionStateManager.java`

---

### 3.3 对话记忆 (ChatMemory)

#### 存储策略
```java
// 保存到 Redis 的消息类型
1. UserMessage              // 用户输入
2. AiMessage                // AI回复（仅保存text，不保存toolExecutionRequests）
3. ToolExecutionResultMessage  // 业务工具执行结果（排除控制流和SKILL工具）

// 清除策略
if (SKILL切换) {
    清空所有工具缓存;
} else if (有w_操作工具执行) {
    清空前序工具缓存;  // 避免脏数据影响后续对话
}
```

#### 缓存优化
```java
// 业务工具消息跨轮对话缓存（REQ-33909）
// 场景：查询余额 → 用户追问利息 → 直接从缓存读取余额，无需重复调用
saveChatMemory() {
    if (skillChanged) {
        清空所有工具缓存;  // 新SKILL，旧工具结果已失效
    } else if (lastActionToolIndex >= 0) {
        清空前序工具缓存;  // w_工具执行改变了状态，旧工具结果已失效
        保存 lastActionToolIndex 之后的工具消息;
    } else {
        保存所有业务工具消息;
    }
}
```

**代码位置**:
- 存储实现: `RedisChatMemoryStore.java`
- 保存逻辑: `CsAgentRobotExecutor.java:647` (saveChatMemory方法)

---

### 3.4 并发控制

#### 分布式锁
```java
// 锁定时间动态计算
long leaseTime = maxLoops * llmTimeoutMs * 1.2;  // 预留20%缓冲

// 使用
sessionLockManager.executeWithLock(
    sessionId,
    waitTimeSeconds = 5,      // 等待锁超时
    leaseTimeSeconds,         // 锁持有时间
    () -> {
        // ReAct循环执行
    }
);

// 降级策略
catch (LockException) {
    if (message.contains("会话正在处理中")) {
        返回并发冲突错误;
    } else {
        降级为无锁执行;  // 分布式锁故障时的容错
    }
}
```

**代码位置**: `SessionLockManager.java`、`CsAgentRobotExecutor.java:132`

---

## 四、数据持久化

### 4.1 数据库表设计

#### 表结构
```sql
-- 对话消息表
CREATE TABLE cs_agent_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id VARCHAR(64),
    session_id VARCHAR(64),
    user_id VARCHAR(64),
    level VARCHAR(10),           -- L1/L2
    skill_name VARCHAR(255),     -- 使用的SKILL（逗号分隔）
    user_message TEXT,
    ai_response TEXT,
    exec_time_ms INT,           -- 端到端执行时间
    context JSON,               -- LLM参数等上下文
    created_at DATETIME,
    INDEX idx_session_id (session_id),
    INDEX idx_user_id (user_id)
);

-- LLM调用追踪表
CREATE TABLE cs_agent_llm_trace (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    llm_trace_id VARCHAR(64),
    message_id VARCHAR(64),
    session_id VARCHAR(64),
    react_num INT,              -- ReAct循环序号
    model_name VARCHAR(64),
    input_messages JSON,        -- 输入消息列表
    tools JSON,                 -- 可用工具列表
    output_ai_message JSON,     -- AI输出
    input_tokens INT,
    output_tokens INT,
    latency_ms INT,
    created_at DATETIME,
    INDEX idx_message_id (message_id),
    INDEX idx_session_id (session_id)
);

-- 工具调用记录表
CREATE TABLE cs_agent_tool_call (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tool_call_id VARCHAR(64),
    llm_trace_id VARCHAR(64),   -- 关联到LLM调用
    message_id VARCHAR(64),
    session_id VARCHAR(64),
    tool_name VARCHAR(64),
    arguments JSON,
    result TEXT,
    status VARCHAR(20),         -- SUCCESS/FAILURE
    error_message TEXT,
    latency_ms INT,
    created_at DATETIME,
    INDEX idx_llm_trace_id (llm_trace_id),
    INDEX idx_session_id (session_id)
);
```

**建表脚本**: `src/main/resources/db/schema.sql`

---

### 4.2 异步持久化机制

#### 事件驱动架构
```java
// 事件发布
@Component
public class AgentEventPublisher {
    void publishMessage(CsAgentMessage message);     // 对话消息
    void publishLlmTrace(CsAgentLlmTrace trace);     // LLM追踪
    void publishToolCall(CsAgentToolCall toolCall);  // 工具调用
}

// 事件监听（异步持久化）
@Component
public class AgentEventListener {
    @Async("csAgentPersistenceExecutor")
    @EventListener
    public void handleMessageEvent(MessageEvent event) {
        csAgentMessageMapper.insert(event.getMessage());
    }
}
```

#### 线程池配置
```yaml
cs.agent.persistence:
  enabled: true
  async: true
  thread-pool-size: 2       # 核心线程数
  queue-size: 1000          # 队列大小
```

**拒绝策略**: `CallerRunsPolicy`（降级为同步执行）

**代码位置**:
- 事件发布: `AgentEventPublisher.java`
- 事件监听: `AgentEventListener.java`
- 实体类: `persistence/entity/`

---

## 五、配置管理

### 5.1 完整配置示例

```yaml
cs.agent:
  # L1配置
  l1:
    model: pub_deepSeek-v3-latest_cloud
    system-prompt: classpath:prompts/l1_system.md
    max-loops: 3

  # L2配置
  l2:
    model: pub_deepSeek-v3-latest_cloud
    system-prompt: classpath:prompts/l2_system.md
    max-loops: 5

  # LLM配置
  llm:
    base-url: http://llmgateway.apps01.ali-bj-sit03.shuheo.net
    token: ${LLM_TOKEN}
    timeout-ms: 60000
    temperature: 1.3
    max-tokens: 2000

  # 记忆配置
  memory:
    max-messages: 20          # 最多保留20条历史消息
    expire-minutes: 30        # 会话30分钟过期

  # Redis配置
  redis:
    host: redis01.redis.ali-bj-dev01.shuheo.net
    port: 6379
    database: 10
    session-ttl-minutes: 30
    skill-cache-ttl-minutes: 60
    key-prefix: cs:agent

  # 持久化配置
  persistence:
    enabled: true
    async: true
    thread-pool-size: 2
    queue-size: 1000

  # SKILL缓存预热
  skill-cache-warmup:
    enabled: true
    batch-size: 50

  # 动态配置工具
  tools:
    definitions: |
      [{
        "name": "w_cancel_auto_repay",
        "description": "取消自动还款",
        ...
      }]
```

### 5.2 动态配置支持

**使用 @DynamicValue 注解**：
```java
@DynamicValue("${cs.agent.l1.max-loops:3}")
private Integer maxLoops;
```

支持运行时动态刷新（通过公司 bizconfig-starter）

**代码位置**: `CsAgentProperties.java`

---

## 六、关键流程时序图

### 6.1 完整对话流程

```
用户    →  TextEngine主模块  →  CsAgentRobotExecutor  →  Redis  →  LLM  →  ToolRegistry
 │             │                     │                    │       │         │
 │ 1. 提问     │                     │                    │       │         │
 ├──────────>  │                     │                    │       │         │
 │             │ 2. 调用execute()    │                    │       │         │
 │             ├──────────────────> │                    │       │         │
 │             │                     │ 3. 加锁            │       │         │
 │             │                     ├──────────────────> │       │         │
 │             │                     │ 4. 加载会话状态     │       │         │
 │             │                     ├──────────────────> │       │         │
 │             │                     │ 5. 加载对话历史     │       │         │
 │             │                     ├──────────────────> │       │         │
 │             │                     │ 6. 构建Prompt      │       │         │
 │             │                     │ 7. 调用LLM         │       │         │
 │             │                     ├────────────────────────────>│         │
 │             │                     │ 8. LLM返回工具调用  │       │         │
 │             │                     │<────────────────────────────┤         │
 │             │                     │ 9. 执行工具         │       │         │
 │             │                     ├──────────────────────────────────────>│
 │             │                     │ 10. 工具执行结果    │       │         │
 │             │                     │<──────────────────────────────────────┤
 │             │                     │ 11. 再次调用LLM     │       │         │
 │             │                     │ 12. LLM返回最终答案 │       │         │
 │             │                     │ 13. 保存对话历史    │       │         │
 │             │                     ├──────────────────> │       │         │
 │             │ 14. 返回FlowResult  │                    │       │         │
 │             │<────────────────────┤                    │       │         │
 │ 15. 回复    │                     │                    │       │         │
 │<───────────┤                     │                    │       │         │
```

---

## 七、开发指南

### 7.1 添加新的注解工具

```java
// 1. 创建工具类
@Component
public class MyBusinessTools {

    @Tool(name = "r_query_balance",
          value = "查询用户账户余额，返回可用余额和总额度")
    public String queryBalance(
            @P("用户ID，从会话中自动获取") String userId) {

        // 2. 实现业务逻辑
        BigDecimal balance = balanceService.getBalance(userId);

        // 3. 返回JSON格式结果
        return JSON.toJSONString(Map.of(
            "success", true,
            "balance", balance,
            "message", "查询成功"
        ));
    }
}

// 4. 工具会自动注册（通过 ToolAutoRegisterConfig）
```

---

### 7.2 添加新的动态配置工具

```yaml
# 1. 在配置文件中定义
cs.agent.tools.definitions: |
  [{
    "name": "w_apply_credit_increase",
    "description": "申请提额",
    "http": {
      "serviceId": "credit-service",
      "method": "POST",
      "path": "/api/v1/credit/apply"
    },
    "fixedParams": {
      "source": "agent",
      "channel": "cs"
    },
    "contextParams": {
      "uid": "uid"
    },
    "parameters": [
      {
        "name": "amount",
        "type": "integer",
        "required": true,
        "description": "申请额度（元）"
      }
    ]
  }]

# 2. 重启应用，工具自动注册（通过 ToolAutoRegisterConfig）
```

---

### 7.3 调试技巧

#### 启用详细日志
```yaml
logging.level:
  cn.caijiajia.textengine.agent.cs: DEBUG
  dev.langchain4j: DEBUG
```

#### 查看ReAct执行过程
```bash
# 搜索日志关键字
grep "ReAct 循环第" application.log
grep "LLM 返回" application.log
grep "工具执行" application.log
```

#### Redis调试命令
```bash
# 查看会话状态
redis-cli> GET cs:agent:session:{sessionId}:level
redis-cli> HGETALL cs:agent:session:{sessionId}:active_skills

# 查看对话历史
redis-cli> LRANGE cs:agent:chat_memory:{sessionId} 0 -1
```

---

## 八、性能优化建议

### 8.1 缓存策略
- **SKILL详情**: Caffeine本地缓存60分钟
- **对话历史**: Redis + 最大20条限制
- **工具结果**: 跨轮对话缓存（w_工具后清空）

### 8.2 并发控制
- 分布式锁保护会话级并发
- LLM调用超时60秒
- 异步持久化（拒绝策略：CallerRunsPolicy）

### 8.3 降级策略
- 分布式锁故障 → 无锁执行
- 知识库服务不可用 → 返回空SKILL列表
- 持久化失败 → 记录日志但不影响主流程

---

## 九、常见问题FAQ

### Q1: 为什么有时候工具调用结果不生效？
**A**: 检查是否有`w_`操作工具执行，操作工具会清空前序工具缓存。例如：先查询余额→取消自动还款→再问余额，第二次会重新调用查询工具。

### Q2: 如何让LLM优先使用某个SKILL的工具？
**A**: 在SKILL的`tools`字段中声明工具名称，系统会自动过滤出SKILL相关工具。

### Q3: 为什么达到最大循环次数还是没答案？
**A**: 检查是否LLM在最后一次循环仍尝试调用工具。系统会强制修改SystemPrompt要求输出答案，但模型仍可能不遵守。建议调整Prompt或增加循环次数。

### Q4: Redis宕机会怎样？
**A**: 会话状态丢失，每次对话从L1开始。对话历史丢失，无法维持多轮上下文。建议配置Redis高可用。

### Q5: 如何测试新工具？
**A**:
1. 单元测试：`ToolRegistryTest.java`
2. 集成测试：`CsAgentChatClient.java`（发起真实对话）
3. 生产验证：配置动态工具 → 发布 → 观察LLM调用日志

---

## 十、关键文件索引

```
textengine-agent-cs/
├── pom.xml                                 # Maven依赖（Langchain4j 1.11.0）
├── src/main/java/cn/caijiajia/textengine/agent/cs/
│   ├── service/
│   │   └── CsAgentRobotExecutor.java       # 🔥 主执行器（849行）
│   ├── agent/
│   │   ├── context/
│   │   │   ├── AgentContext.java           # Agent上下文
│   │   │   ├── AgentLevel.java             # L1/L2枚举
│   │   │   └── LoopResult.java             # 循环结果
│   │   ├── llm/
│   │   │   ├── LlmCaller.java              # LLM调用器
│   │   │   └── FlowController.java         # 流程控制器
│   │   ├── tools/
│   │   │   ├── ToolExecutor.java           # 工具执行器
│   │   │   └── ToolsBuilder.java           # 工具列表构建器
│   │   ├── prompt/
│   │   │   └── PromptBuilder.java          # Prompt构建器
│   │   └── extension/
│   │       ├── SessionStateManager.java     # 会话状态管理
│   │       ├── RedisChatMemoryStore.java    # 对话记忆存储
│   │       └── SessionLockManager.java      # 分布式锁
│   ├── tool/
│   │   ├── ToolRegistry.java               # 🔥 工具注册中心
│   │   ├── ControlTools.java               # 控制流工具
│   │   ├── SkillTools.java                 # SKILL工具
│   │   ├── AnnoToolCaller.java             # 注解工具执行器
│   │   └── ConfigToolCaller.java           # 配置工具执行器
│   ├── skill/
│   │   └── SkillManager.java               # 🔥 SKILL管理器
│   ├── config/
│   │   ├── CsAgentProperties.java          # 配置属性
│   │   ├── CsAgentConfiguration.java       # 配置类
│   │   └── ToolAutoRegisterConfig.java     # 工具自动注册
│   ├── event/
│   │   ├── AgentEventPublisher.java        # 事件发布器
│   │   └── AgentEventListener.java         # 事件监听器
│   └── persistence/
│       ├── entity/                         # 实体类
│       └── mapper/                         # MyBatis Mapper
└── src/main/resources/
    ├── prompts/
    │   ├── l1_system.md                    # L1系统Prompt
    │   └── l2_system.md                    # L2系统Prompt
    └── db/
        └── schema.sql                       # 建表脚本
```

---

## 十一、后续优化方向

1. **流式响应支持**: 当前为非流式，可改造为SSE流式输出
2. **多模态支持**: 支持图片、文档输入
3. **工具重试机制**: 工具执行失败时的智能重试
4. **成本优化**: 不同问题类型使用不同模型（简单问题用小模型）
5. **AB测试框架**: 支持多版本Prompt和模型的在线对比

---

## 十二、技术栈依赖

### 核心依赖
```xml
<!-- Langchain4j 核心 -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j</artifactId>
    <version>1.11.0</version>
</dependency>

<!-- Langchain4j OpenAI 集成 -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-open-ai</artifactId>
    <version>1.11.0</version>
</dependency>

<!-- Spring Boot -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter</artifactId>
</dependency>

<!-- Spring Cloud OpenFeign -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>

<!-- Caffeine 缓存 -->
<dependency>
    <groupId>com.github.ben-manes.caffeine</groupId>
    <artifactId>caffeine</artifactId>
</dependency>

<!-- 公司内部依赖 -->
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>mybatis-starter</artifactId>
</dependency>
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>redis-starter</artifactId>
</dependency>
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>distributed-lock-redis-starter</artifactId>
</dependency>
```

---

## 十三、版本历史

### v1.0.0 (2026-03-06)
- ✅ 初始版本发布
- ✅ 实现 ReAct 循环执行
- ✅ 支持 L1/L2 双层架构
- ✅ SKILL 动态加载机制
- ✅ 工具系统（注解 + 动态配置）
- ✅ 异步持久化

### v1.1.0 (2026-03-11)
- ✅ 业务工具消息跨轮对话缓存（REQ-33909）
- ✅ 调整 L1/L2 最大循环次数为 4
- ✅ 统一工具命名规范（i_/r_/w_ 前缀）
- ✅ 优化 Prompt 片段设计

---

**文档版本**: v1.0
**最后更新**: 2026-03-11
**维护者**: zhangshixi + claude

如有疑问，请查看代码注释或联系架构组。
