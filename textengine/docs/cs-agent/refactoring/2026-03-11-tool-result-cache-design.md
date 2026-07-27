# 业务工具调用结果跨轮对话缓存设计

> 作者: zhangshixi + claude
> 日期: 2026-03-11
> 状态: 待评审

---

## 1. 背景与目标

### 1.1 问题现状

当前 `CsAgentRobotExecutor` 在单次用户对话的 ReAct 循环中，工具调用结果会添加到 `messages` 列表中供后续循环使用。但在 `saveChatMemory()` 时，只保存了 `UserMessage` 和最终 `AiMessage`，**丢弃了中间的工具调用过程**。

这导致第二次用户对话时，LLM 看不到第一次对话中的��具执行结果。如果用户再次询问相同信息，模型会重复决策调用工具，产生不必要的 API 调用。

### 1.2 设计目标

- 减少同一 SKILL 上下文内重复的业务 API 调用
- 将业务工具的调用结果持久化到 ChatMemory，跨轮对话复���
- 操作类工具（`w_` 前缀）执行后，自动清空时间前序的工具结果缓存
- 切换 SKILL 时，清空所有业务工具缓存

### 1.3 适用范围

- 仅针对**业务工具**
- 控制流工具（`i_escalate_to_l2_tool`, `i_to_human_tool`, `i_out_of_scope_tool`）按现有逻辑处理
- SKILL 工具（`i_set_skill_tool`, `i_clear_skill_tool`）按现有逻辑处理
- 转人工、超出范围时，`FlowController.clearSessionContext()` 会清空全部 ChatMemory，工具缓存随之清除，无需额外处理

---

## 2. 工具分类体系

### 2.1 分类定义

| 分类 | 示例 | 命名规则 | 缓存策略 |
|------|------|---------|---------|
| **控制流工具** | `i_escalate_to_l2_tool`, `i_to_human_tool`, `i_out_of_scope_tool` | `ToolsBuilder.CONTROL_FLOW_TOOLS` | 不缓存，按现有逻辑 |
| **SKILL 工具** | `i_set_skill_tool`, `i_clear_skill_tool` | `ToolsBuilder.SKILL_MANAGEMENT_TOOLS` | 不缓存，按现有逻辑 |
| **业务查询工具** | `r_query_order_list`, `get_user_info` | 不以 `w_` 开头 | 结果缓存到 ChatMemory |
| **业务操作工具** | `w_refund_order`, `w_cancel_order` | 以 `w_` 开头 | 结果缓存，但执行后清空时间前序缓存 |

### 2.2 判断规则

```
isControlFlowTool(name)  → ToolsBuilder.CONTROL_FLOW_TOOLS.contains(name)
isSkillTool(name)        → ToolsBuilder.SKILL_MANAGEMENT_TOOLS.contains(name)
isBusinessTool(name)     → !isControlFlowTool(name) && !isSkillTool(name)
isActionTool(name)       → isBusinessTool(name) && name.startsWith("w_")
isQueryTool(name)        → isBusinessTool(name) && !name.startsWith("w_")
```

### 2.3 命名规范约定

- **查询类工具**：`query_*`, `get_*`, `search_*`, `list_*` 等
- **操作类工具**：必须以 `w_` 前缀开头，如 `w_refund_order`, `w_cancel_order`, `w_update_user_info`

---

## 3. 缓存策略

### 3.1 缓存边界

- 缓存以 **SKILL ���边界**，切换 SKILL 时清空所有业务工具缓存
- 缓存存储在 Redis ChatMemory 中，与对话历史共存
- 会话过期时（Redis TTL），缓存自动清空

### 3.2 缓存失效规则

| 触发条件 | 失效范围 | 说明 |
|---------|---------|------|
| **操作类工具执行后** | 清空时间前序的所有工具结果缓存 | 保留操作工具自身的执行结果 |
| **切换 SKILL** | 清空所有业务工具缓存 | 不同 SKILL 的数据不应跨域共享 |
| **转人工 / 超出范围** | 清空全部 ChatMemory | 现有逻辑，无需额外处理 |
| **会话过期** | Redis TTL 自动清空 | 现有逻辑，无需额外处理 |

### 3.3 "时间前序"清空逻辑

当执行 `w_` 前缀的操作类工具后，清空该工具执行之前（时间上的前序）的所有工具结果缓存。

示例：`query_order → query_user → w_refund → query_status`

- `w_refund` 执行后，清空前序的 `query_order` 和 `query_user` 缓存
- `w_refund` 自身的结果保留
- `query_status`（如果在后续循环中执行）的结果保留

### 3.4 场景验证

| 场景 | 行为 | 结果 |
|------|------|------|
| `query_order → 下一轮 query_order` | 第二轮使用缓存 | ✅ 减少 API 调用 |
| `query_order → w_refund → 下一轮 query_order` | `w_refund` 清空前序 `query_order` 缓存，下一轮重新调用 | ✅ 数据准确 |
| `query_order → w_refund → query_user` | `w_refund` 清空前序 `query_order`，`query_user` 正常执行并缓存 | ✅ 不误伤后序 |
| `SKILL_A.query → 切换 SKILL_B → query` | 切换时清空所有缓存，重新查询 | ✅ SKILL 隔离 |
| `query_order → w_refund(结果缓存) → 下一轮问退款结果` | `w_refund` 结果保留，LLM 直接使用 | ✅ 操作结果可复用 |

---

## 4. 实现方案

### 4.1 关键设计决策

**缓存更新时机：ReAct 循环结束后统一异步处理**

缓存操作（保存工具结果、清空前序缓存、SKILL 切换清空）都是为**下一轮对话**服务的。当前 ReAct 循环中 `messages` 列表已经包含完整的工具调用过程，不依赖 Redis 缓存。

优点：
- 不增加 ReAct 循环的延迟（Redis 操作不在关键路径上）
- 逻辑集中，容易维护
- 与现有的 `saveChatMemory()` 和 `publishMessage()` 模式一致
- 即使异步失败，当前轮对话不受影响（退化为"重新调用工具"，不会出错）

### 4.2 代码改动点

#### 改动 1：`ToolsBuilder` — 新增工具分类方法

**文件**: `agent/tools/ToolsBuilder.java`

新增静态方法：

```java
/**
 * 判断是否为业务工具（非控制流、非 SKILL 工具）
 */
public static boolean isBusinessTool(String toolName) {
    return !isControlFlowTool(toolName) && !SKILL_MANAGEMENT_TOOLS.contains(toolName);
}

/**
 * 判断是否为操作类业务工具（w_ 前缀）
 */
public static boolean isActionTool(String toolName) {
    return isBusinessTool(toolName) && toolName.startsWith("w_");
}

/**
 * 判断是否为查询类业务工具
 */
public static boolean isQueryTool(String toolName) {
    return isBusinessTool(toolName) && !toolName.startsWith("w_");
}
```

---

#### 改动 2：`RedisChatMemoryStore` — 扩展消息类型支持

**文件**: `agent/extension/RedisChatMemoryStore.java`

**2a. 扩展序列化格式**

新增两种消息类型的序列化/反序列化支持：

```json
// 现有：UserMessage
{"type": "USER", "text": "我的会员信息"}

// 现有：AiMessage（纯文本）
{"type": "AI", "text": "您的会员信息如下..."}

// 新增：AiMessage（含工具调用请求）
{
  "type": "AI_TOOL_CALL",
  "toolRequests": [
    {"id": "call_xxx", "name": "r_query_order_list", "arguments": "{\"userId\":\"123\"}"}
  ]
}

// 新增：ToolExecutionResultMessage（工具执行结果）
{
  "type": "TOOL_RESULT",
  "id": "call_xxx",
  "toolName": "r_query_order_list",
  "text": "{\"orders\":[...]}"
}
```

**2b. 修改 `addMessage()` 方法**

移除对 `ToolExecutionResultMessage` 和含 `toolExecutionRequests` 的 `AiMessage` 的过滤，允许保存这两种类型。

**2c. 新增 `clearToolResultMessages(sessionId)` 方法**

清空指定 session 中所有工具相关的消息（`AI_TOOL_CALL` + `TOOL_RESULT`），保留纯文本的 `USER` 和 `AI` 消息。

实现思路：
1. 从 Redis List 读取所有消息
2. 过滤掉 `type` 为 `AI_TOOL_CALL` 和 `TOOL_RESULT` 的消息
3. 将过滤后的列表写回 Redis

---

#### 改动 3：`CsAgentRobotExecutor` — ReAct 循环结束后统一处理缓存

**文件**: `service/CsAgentRobotExecutor.java`

**3a. ReAct 循环中收集工具调用消息**

在 ReAct 循环中，新增一个临时列表 `toolCallMessages`，收集需要持久化的**业务工具**调用消息：

```java
// ReAct 循环中（第386-394行附近）
List<ToolExecutionResultMessage> toolResults = toolExecutor.executeTools(...);

// 将 AI 消息和工具结果添加到 messages 列表（现有逻辑不变）
messages.add(aiMessage);
messages.addAll(toolResults);

// 新增：收集业务工具调用消息，用于循环结束后持久化
collectBusinessToolMessages(toolCallMessages, aiMessage, toolResults);
```

`collectBusinessToolMessages()` 方法：过滤出业务工具相关的 `AiMessage`（含 tool_calls）和 `ToolExecutionResultMessage`，排除控制流和 SKILL 工具。

**3b. 跟踪 SKILL 变更和 w_ 工具执行**

在 ReAct 循环中记录两个标志位：
- `skillChanged`：是否发生了 SKILL 切换
- `actionToolExecutedIndex`：最后一个 `w_` 工具执行的位置（用于"时间前序"清空）

**3c. 扩展 `saveChatMemory()` 方法**

在 ReAct 循环结束后，统一异步处理缓存：

```java
private void saveChatMemory(String sessionId, String userMessage, LoopResult loopResult,
                            List<ChatMessage> toolCallMessages, boolean skillChanged,
                            int actionToolExecutedIndex) {
    try {
        // 1. 如果 SKILL 切换了，先清空所有工具缓存
        if (skillChanged) {
            chatMemoryStore.clearToolResultMessages(sessionId);
        }
        // 2. 如果有 w_ 工具执行，清空前序工具缓存
        else if (actionToolExecutedIndex >= 0) {
            chatMemoryStore.clearToolResultMessages(sessionId);
        }

        // 3. 保存用户消息（现有逻辑）
        chatMemoryStore.addMessage(sessionId, UserMessage.from(userMessage));

        // 4. 保存业务工具调用消息（新增）
        //    如果有 w_ 工具执行，只保存 actionToolExecutedIndex 之后的消息
        List<ChatMessage> messagesToSave = filterByActionIndex(toolCallMessages, actionToolExecutedIndex);
        for (ChatMessage msg : messagesToSave) {
            chatMemoryStore.addMessage(sessionId, msg);
        }

        // 5. 保存 AI 最终回复（现有逻辑）
        String aiResponse = buildResponseMessage(loopResult);
        chatMemoryStore.addMessage(sessionId, AiMessage.from(aiResponse));

    } catch (Exception e) {
        log.error("保存对话历史失败: sessionId={}", sessionId, e);
    }
}
```

---

#### 不需要改动的代码

| 文件 | 原因 |
|------|------|
| `ToolExecutor.java` | 工具执行逻辑不变，缓存操作在 ReAct 循环结束后统一处理 |
| `FlowController.java` | 控制流逻辑不变，转人工/超出范围时 `clearSessionContext()` 已清空全部 ChatMemory |
| `ControlTools.java` | 控制流工具定义不变 |
| `SkillTools.java` | SKILL 工具定义不变 |
| `SessionStateManager.java` | 会话状态管理不变 |
| `AgentContext.java` | 无需新增字段，循环中用局部变量跟踪即可 |

---

## 5. 数据流示意

### 5.1 正常查询流程（跨轮复用）

```
=== 第一轮对话 ===
User: "查询我的会员信息"
  → ReAct 循环
    → LLM 决策调用 r_query_order_list
    → 工具执行，返回结果
    → LLM 生成最终答案
  → 循环结束，异步保存到 ChatMemory:
    [USER] "查询我的会员信息"
    [AI_TOOL_CALL] r_query_order_list(...)
    [TOOL_RESULT] r_query_order_list → {orders: [...]}
    [AI] "您的会员信息如下..."

=== 第二轮对话 ===
User: "我的会员什么时候到期"
  → 加载 ChatMemory（包含上一轮的工具调用结果）
  → ReAct 循环
    → LLM 看到上一轮的 r_query_order_list 结果
    → 直接基于缓存数据回答，无需重复调用工具 ✅
  → 循环结束
```

### 5.2 操作后重新查询流程

```
=== 第一轮对话 ===
User: "查询我的订单"
  → r_query_order_list → 结果缓存

=== 第二轮对话 ===
User: "我要退款"
  → ReAct 循环
    → LLM 看到上一轮 r_query_order_list 结果（知道有哪些订单）
    → LLM 决策调用 w_refund_order
    → 工具执行成功
  → 循环结束，异步处理:
    → 检测到 w_ 工具执行，清空 ChatMemory 中前序的工具缓存
    → 保存: [USER] + [AI_TOOL_CALL] w_refund + [TOOL_RESULT] w_refund结果 + [AI]

=== 第三轮对话 ===
User: "现在我的订单状态是什么"
  → 加载 ChatMemory（前序查询缓存已清空，只有 w_refund 结果）
  → LLM 重新调用 r_query_order_list ✅ 获取最新数据
```

### 5.3 SKILL 切换流程

```
=== SKILL_A 上下文 ===
User: "查询我的订单"
  → [SKILL_A] r_query_order_list → 结果缓存

=== 切换到 SKILL_B ===
User: "我要投诉"
  → ReAct 循环中 LLM 调用 i_set_skill_tool 切换到 SKILL_B
  → 循环结束，异步处理:
    → 检测到 SKILL 切换，清空所有工具缓存
    → 保存新的对话内容
```

---

## 6. 风险与降级

| 风险 | 影响 | 降级策略 |
|------|------|---------|
| 异步写入 Redis 失败 | 下一轮缓存缺失 | 退化为重新调用工具，不影响正确性 |
| ChatMemory 消息数超限 | 早期的工具缓存被自动裁剪 | 被裁剪的缓存会被 LLM 重新调用工具获取 |
| 序列化/反序列化异常 | 单条消息丢失 | 跳过异常消息，不影响其他消息 |
| Redis 不可用 | 所有缓存失效 | 每轮对话独立运行，与当前行为一致 |

---

## 7. 后续可扩展方向

- **工具级别 TTL**：为不同工具配置独立的缓存过期时间
- **工具依赖声明**：声明工具间的依赖关系，`w_` 工具执行后只清空相关的查询缓存，而非所有前序缓存
- **缓存命中率统计**：统计工具缓存的命中率，评估优化效果
