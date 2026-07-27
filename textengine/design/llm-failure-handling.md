# LLM 调用失败处理清单

## 处理矩阵

| 场景 | 调用入口 | 调用层异常类型 | 是否重试 | 业务层处理方式 |
| --- | --- | --- | --- | --- |
| reply 回复生成 | `generateReply` | `UNKNOWN`：LLM 配置无效，如 `baseUrl` 为空或非法 | 否 | 返回 `ERROR_TRANSFER_TO_HUMAN`，转人工，用户侧话术取 `FlowConfigs.llmPromptConfig.purposeConfigs[tenantCode][REPLY_GENERATE].fallbackReply` |
| reply 回复生成 | `generateReply` | `PARSE_ERROR`：Chat Completions 响应 JSON 非法、结构非法、`content` 为空 | 否 | 返回 `ERROR_TRANSFER_TO_HUMAN`，转人工，用户侧话术取 reply 生成用途的 `fallbackReply` |
| reply 回复生成 | `generateReply` | `NETWORK_ERROR`：HTTP 调用抛 `RuntimeException` | 否 | 返回 `ERROR_TRANSFER_TO_HUMAN`，转人工，用户侧话术取 reply 生成用途的 `fallbackReply` |
| reply 回复生成 | `generateReply` | 调用过程抛 `RuntimeException` | 否 | 调用方捕获异常，返回 `ERROR_TRANSFER_TO_HUMAN`，不再向用户返回渲染后的 `prompt` |
| 意图识别 | `classifyIntent` | `UNKNOWN`：LLM 配置无效或请求 `messages` 协议非法 | 否 | 返回 `ERROR_TRANSFER_TO_HUMAN`，转人工，用户侧话术取 `FlowConfigs.llmPromptConfig.purposeConfigs[tenantCode][INTENT_CLASSIFY].fallbackReply` |
| 意图识别 | `classifyIntent` | `PARSE_ERROR`：Chat Completions 响应 JSON 非法、结构非法、`content` 为空 | 否 | 返回 `ERROR_TRANSFER_TO_HUMAN`，转人工，用户侧话术取意图识别用途的 `fallbackReply` |
| 意图识别 | `classifyIntent` | `NETWORK_ERROR`：HTTP 调用抛 `RuntimeException` | 否 | 返回 `ERROR_TRANSFER_TO_HUMAN`，转人工，用户侧话术取意图识别用途的 `fallbackReply` |
| 意图识别 | `classifyIntent` | 业务协议非法：`content` 非 JSON、缺 `matchedTo/reply`、字段类型非法 | 是，最多 1 次 | 重试成功则继续意图识别；重试后仍失败则返回 `PARSE_ERROR`，业务层转人工并返回配置兜底话术 |
| 意图识别 | `classifyIntent` | 调用过程抛 `RuntimeException` | 否 | 调用方捕获异常，返回 `ERROR_TRANSFER_TO_HUMAN`，转人工并返回配置兜底话术 |
| 参数采集 | `extractParams` | `UNKNOWN`：LLM 配置无效或请求 `messages` 协议非法 | 否 | `ParamCollectHelper` 返回 `llmSuccess=false`，不更新参数快照 |
| 参数采集 | `extractParams` | `PARSE_ERROR`：Chat Completions 响应 JSON 非法、结构非法、`content` 为空 | 否 | 返回 `llmSuccess=false`，不更新参数快照，保留可用 `replyText` |
| 参数采集 | `extractParams` | `NETWORK_ERROR`：HTTP 调用抛 `RuntimeException` | 否 | 返回 `llmSuccess=false`，不更新参数快照 |
| 参数采集 | `extractParams` | 业务协议非法：`content` 非 JSON、缺 `reply/extracted`、`extracted` 非 JSON object、字段类型非法 | 是，最多 1 次 | 重试成功则更新参数快照；重试后仍失败则返回 `PARSE_ERROR`，业务层返回 `llmSuccess=false` |
| 参数采集 | `extractParams` | 返回 `null`、`success=false` 或 `extracted=null` | 否 | 返回 `llmSuccess=false`，不更新参数快照，`replyText` 尽量取 `response.reply` |

## 补充说明

- `reply` 场景不做业务协议校验，所以没有协议非法重试；失败时不再把节点 prompt 当作用户话术返回。
- `意图识别` 和 `参数采集` 只有在 LLM 调用成功但业务协议非法时，才通过 `callLlmWithProtocolRetry` 重试一次。
- 如果第一层 `callLlm` 已经失败，例如网络失败、配置失败、Chat Completions 外层响应解析失败，则不会进入业务协议重试。
- `reply` 和 `意图识别` 的失败兜底话术均通过 `FlowConfigs.llmPromptConfig` 按租户和 `LlmPurpose` 配置；当前租户未配置时回退 `default` 租户，再未配置时使用系统默认话术。
- `HTTP_ERROR`、`AUTH_FAILED`、`RATE_LIMITED`、`READ_TIMEOUT`、`SERVICE_UNAVAILABLE` 当前枚举存在，但 `LlmServiceImpl` 中没有细分映射，实际会被归入 `NETWORK_ERROR` 或其他泛化错误。

## 相关代码

- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/CallErrorType.java`
