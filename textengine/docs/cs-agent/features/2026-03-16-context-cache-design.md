# 客服 Agent 显式上下文缓存设计

## 背景

不同大模型服务厂商（阿里 Qwen、字节火山 Doubao 等）支持上下文缓存功能，可缓存请求的公共前缀，减少重复计算，降低 token 成本。

- **显式缓存计费**：创建缓存按输入 Token 单价 125%，命中缓存仅 10%
- **当前目标**：优先实现阿里 Qwen 的显式缓存，Doubao 仅预留扩展点

## 两家厂商显式缓存对比

| 维度 | 阿里 Qwen | 火山 Doubao |
|------|-----------|------------|
| 协议 | Chat Completions API | Responses API |
| 缓存标记 | messages content 块中 `cache_control: {"type": "ephemeral"}` | 请求体 `caching: {"type": "enabled"}` |
| 单次请求最多标记数 | 4 个 | 请求级开关 |
| 最小缓存 Token 数 | 1024 | 未明确 |
| 缓存有效期 | 5 分钟（命中后重置） | `expire_at` 控制，默认 3 天 |
| 命中机制 | 前缀匹��，选最长匹配 | `previous_response_id` 串联 |

## System Prompt 缓存分层设计

### Prompt 结构稳定性分析

PromptBuilder 构建的 System Prompt 包含 5 个部分，稳定性逐级递减：

| 序号 | 内容 | 稳定性 | 共享范围 |
|------|------|--------|---------|
| ① | 基础 System Prompt (l1/l2_system.md) | 静态 | 所有同级别会话 |
| ② | Skills Metadata 列表 | 半静态（Caffeine 60min） | 所有同级别会话 |
| ③a | 当前 SKILL 主内容 | 按会话变化 | 相同 SKILL 的会话 |
| ③b | 当前 SKILL References | 按会话变化 | 相同 SKILL + 相同 refs 的会话 |
| ④ | 用户登录状态 | 按用户变化 | 不共享 |
| ⑤ | 工具结果复用提示 | 按请求变化 | 不共享 |

### 3 层缓存标记（共用 3 个，余 1 个）

```
┌──────────────────────────────────────┐
│ ①② 基础 Prompt + Skills Metadata     │ cache_control ← 标记1：全局共享
├──────────────────────────────────────┤
│ ③a SKILL 主内容                      │ cache_control ← 标记2：同 SKILL 共享
├──────────────────────────────────────┤
│ ③b References 内容                   │ cache_control ← 标记3：同 SKILL + 同 refs 共享
├──────────────────────────────────────┤
│ ④⑤ 登录状态 + 工具提示               │ 无标记：每次变化
└──────────────────────────────────────┘
```

### 缓存命中场景

| 场景 | 命中标记 | 缓存收益 |
|------|---------|---------|
| 同级别 + 同 SKILL + 同 refs | 标记1+2+3 全命中 | 最大 |
| 同级别 + 同 SKILL + 不同 refs | 标记1+2 命中 | 较大 |
| 同级别 + 不同 SKILL | 标记1 命中 | 基础 |
| 不同级别 | 无命中 | 仅创建 |

### 目标 JSON 格式

```json
{
  "role": "system",
  "content": [
    {
      "type": "text",
      "text": "①基础Prompt + ②Skills Metadata（所有同级别会话共享）",
      "cache_control": {"type": "ephemeral"}
    },
    {
      "type": "text",
      "text": "③a SKILL主内容（同SKILL会话共享）",
      "cache_control": {"type": "ephemeral"}
    },
    {
      "type": "text",
      "text": "③b References内容（同SKILL+同refs会话共享）",
      "cache_control": {"type": "ephemeral"}
    },
    {
      "type": "text",
      "text": "④登录状态 + ⑤工具提示（不缓存）"
    }
  ]
}
```

## 实现方案

### 核心思路

0 新增类，修改 7 个现有文件。

- **PromptBuilder** 在各段之间插入 `<!-- CACHE_BREAK -->` 分隔标记
- **NettyLangchainHttpClient** 拦截请求 JSON，按分隔标记拆分 system message 为多个 content 块，非末尾块添加 `cache_control`
- **AgentContextHolder** 已有 ThreadLocal 持有 AgentContext，HttpClient 通过它回写缓存指标���LlmCaller 读取后写入 LlmTrace

### 数据流

```
LlmCaller
  → AgentContextHolder 已持有 context（现有机制）
  → chatModel.chat(chatRequest)
    → NettyLangchainHttpClient.execute()
      → tryInjectCacheControl()：检测 Qwen 模型 → 按 CACHE_BREAK 拆分 → 注入 cache_control
      → 发送 HTTP 请求
      → writeCacheUsageToContext()：解析响应 → AgentContextHolder.get() 写入指标
  → LlmCaller 从 context 读取 cachedTokens / cacheCreationTokens
  → 写入 CsAgentLlmTrace
  → 清零 context 缓存字段
```

### 修改文件清单

| 文件 | 改动说明 |
|------|---------|
| `PromptBuilder.java` | 插入 `CACHE_BREAK` 分隔符；`appendCurrentSkills` 拆为 content 和 refs 两段 |
| `NettyLangchainHttpClient.java` | 新增 `tryInjectCacheControl()`、`writeCacheUsageToContext()` 两个 private 方法 |
| `AgentContext.java` | 新增 `cachedTokens`、`cacheCreationTokens` 两个字段 |
| `CsAgentLlmTrace.java` | 新增 `cachedTokens`、`cacheCreationTokens` 两个字段 |
| `LlmCaller.java` | 读取 context 缓存指标、传入 publishLlmTrace、调用后清零 |
| `CsAgentProperties.java` | `LlmConfig` 新增 `cacheEnabled` 配置项 |
| `CsAgentConfiguration.java` | 构建 HttpClient 时传入 `Supplier<Boolean> cacheEnabled` |

### 关键实现

#### PromptBuilder — 分隔标记

```java
private static final String CACHE_BREAK = "\n<!-- CACHE_BREAK -->\n";

public String buildSystemPrompt(AgentContext context) {
    StringBuilder prompt = new StringBuilder();

    // ①② 静态内容（全局缓存）
    prompt.append(promptLoader.getSystemPrompt(context.getLevel()));
    appendSkillsMetadata(prompt, context);

    prompt.append(CACHE_BREAK);  // 标记1 边界

    // ③a SKILL 主内容（同 SKILL 缓存）
    appendSkillsContent(prompt, context);

    prompt.append(CACHE_BREAK);  // 标记2 边界

    // ③b References（同 SKILL + 同 refs 缓存）
    appendSkillsReferences(prompt, context);

    prompt.append(CACHE_BREAK);  // 标记3 边界

    // ④⑤ 动态内容（不缓存）
    appendUserLoginStatus(prompt, context);
    appendToolResultReuseHint(prompt, context);

    return prompt.toString();
}
```

原 `appendCurrentSkills` 方法拆分为 `appendSkillsContent` 和 `appendSkillsReferences`。

#### NettyLangchainHttpClient — JSON 改写

```java
private static final String CACHE_BREAK = "\n<!-- CACHE_BREAK -->\n";

private HttpRequest tryInjectCacheControl(HttpRequest request) {
    JsonNode root = mapper.readTree(request.body());

    // 仅 Qwen 模型注入
    String model = root.path("model").asText("");
    if (!model.toLowerCase().contains("qwen")) {
        return request;
    }

    ArrayNode messages = (ArrayNode) root.get("messages");
    for (JsonNode msg : messages) {
        if ("system".equals(msg.get("role").asText()) && msg.get("content").isTextual()) {
            String content = msg.get("content").asText();
            String[] segments = content.split(CACHE_BREAK);

            ArrayNode contentArray = mapper.createArrayNode();
            for (int i = 0; i < segments.length; i++) {
                if (segments[i].isBlank()) continue;

                ObjectNode part = mapper.createObjectNode()
                    .put("type", "text")
                    .put("text", segments[i]);

                // 最后一段不打标记（动态内容）
                if (i < segments.length - 1) {
                    part.set("cache_control",
                        mapper.createObjectNode().put("type", "ephemeral"));
                }
                contentArray.add(part);
            }

            ((ObjectNode) msg).set("content", contentArray);
            break;
        }
    }
    return rebuildRequest(request, mapper.writeValueAsString(root));
}
```

#### NettyLangchainHttpClient — 缓存指标回写

```java
private void writeCacheUsageToContext(String responseBody) {
    AgentContext ctx = AgentContextHolder.get();
    if (ctx == null) return;

    JsonNode details = mapper.readTree(responseBody)
        .path("usage").path("prompt_tokens_details");
    if (!details.isMissingNode()) {
        ctx.setCachedTokens(details.path("cached_tokens").asInt(0));
        ctx.setCacheCreationTokens(details.path("cache_creation_input_tokens").asInt(0));
        log.info("Cache: cached={}, created={}",
            ctx.getCachedTokens(), ctx.getCacheCreationTokens());
    }
}
```

### 配置

```properties
# 启用 LLM 显式缓存（自动识别 Qwen 模型注入 cache_control）
cs.agent.llm.cache-enabled=true
```

支持 `@DynamicValue` 运行时热更新，关闭后所有请求不注入缓存标记。

### Doubao 未来扩展点

当需要支持火山 Doubao 显式缓存时：

1. `tryInjectCacheControl` 增加 `doubao` 模型分支
2. 将 Chat Completions 请求转换为 Responses API 格式
3. 添加 `caching: {"type": "enabled"}` 参数
4. 请求路径切换为 `/v1/responses`
5. 响应格式适配

如果届时复杂度上升，可将 `tryInjectCacheControl` 提取为策略接口。

### 数据库 DDL

```sql
ALTER TABLE cs_agent_llm_trace
ADD COLUMN cached_tokens INT DEFAULT NULL COMMENT '命中缓存的Token数',
ADD COLUMN cache_creation_tokens INT DEFAULT NULL COMMENT '创建缓存的Token数';
```
