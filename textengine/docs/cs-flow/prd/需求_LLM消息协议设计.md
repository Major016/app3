# LLM 消息协议需求

## 1. 目标

LLM 调用统一使用 Chat Messages 结构，按角色表达系统规则、历史对话和本轮任务。

## 2. 通用协议

每次 LLM 请求必须满足：

- 使用 `messages` 数组。
- 至少包含一条 `user` message。
- 最后一条 message 必须是 `user`，承载本轮任务。
- `system` 只放角色、规则、输出格式和禁止事项。
- 历史对话按真实角色追加为 `user` / `assistant`。
- 不允许把历史对话或用户输入整体拼进 `system`。
- 意图分类和参数提取必须基于本轮有效用户输入。
- 同一轮内部跳转、条件分支、子流程调用、节点重入时，必须继续传递本轮有效用户输入。
- LLM 调用点不得从会话历史中回捞用户消息作为替代输入。
- 没有本轮有效用户输入时，不得调用意图分类或参数提取 LLM。

推荐结构：

```json
[
  {"role": "system", "content": "稳定规则"},
  {"role": "user", "content": "历史用户消息"},
  {"role": "assistant", "content": "历史机器人回复"},
  {"role": "user", "content": "本轮任务输入"}
]
```

## 3. Prompt 配置

每类 LLM 场景独立配置：

| 参数 | 说明 |
|---|---|
| `model` | 模型名称 |
| `temperature` | 生成温度 |
| `historySize` | 最近历史消息数量 |
| `systemTemplate` | `system` 模板 |
| `userTemplate` | 本轮任务 `user` 模板 |

## 4. 占位符填充

模板占位符由引擎在调用 LLM 前填充。

通用占位符：

| 占位符 | 填充值 |
|---|---|
| `{{userInput}}` | 本轮有效用户输入原文 |
| `{{replyMode}}` | `followUp`（继续追问）或 `final`（结束收口） |

意图分类占位符：

| 占位符 | 填充值 |
|---|---|
| `{{candidates}}` | 当前节点所有 `!<userSay>` 出边，按 `to`、`label`、`examples` 拼接 |

参数提取占位符：

| 占位符 | 填充值 |
|---|---|
| `{{rules}}` | 节点 `collectPrompt` 经变量渲染后的文本 |
| `{{params}}` | 待提取参数列表，按 `key`、`type`、`desc`、`collected`、`value` 拼接 |

对话生成占位符：

| 占位符 | 填充值 |
|---|---|
| `{{prompt}}` | `!<reply>.prompt` 经变量渲染后的文本 |

拼接格式：

```text
{{candidates}}:
- to: <目标节点 code>
  label: <意图名称>
  examples:
  - <示例说法1>
  - <示例说法2>

{{params}}:
- key: <参数名>
  type: <string|number|boolean|object|array>
  desc: <参数含义>

{{collectedParams}}:
- key: <已收集参数名>
  type: <string|number|boolean|object|array>
  desc: <参数含义>
  value: <已收集值>
```

## 5. 意图分类

触发时机：当前节点存在 `!<userSay>` 出边，并收到用户输入。

`systemTemplate`：

```text
你是一个意图分类器。根据用户输入，从候选意图中选择最匹配的一项。

输出格式：
- 只返回 JSON：{"matchedTo": "候选编码或空字符串", "reply": "话术"}
- 不要输出说明、前后缀或 markdown。

意图判断：
- `matchedTo` 只能填写候选意图中的 `to` 值。
- 不能填写 label、数字序号、示例语句或自行改写的编码。
- 命中时返回对应 `to`；未命中或无法确认时返回空字符串。
- 不要杜撰候选列表之外的值。

话术生成：
- 命中时 `reply` 为空字符串。
- 未命中时根据 `replyMode` 生成一句话术。
- `followUp` 表示继续追问，引导用户明确意图。
- `final` 表示礼貌收口，不再继续追问。
- 话术自然、简洁、专业，符合文本客服场景。
```

最后一条 `user` message：

```text
请基于候选意图判断用户最新输入应该匹配哪条出边。

用户最新输入：
{{userInput}}

候选意图：
{{candidates}}

当前话术模式：
{{replyMode}}
```

返回 JSON：

```json
{"matchedTo": "目标节点to值或空字符串", "reply": "话术"}
```

处理规则：

- `matchedTo` 命中候选边 `to` 时跳转。
- 未命中时回复 `reply`，并累计询问次数。
- 返回格式非法时重试 1 次；仍失败则按 LLM 调用失败处理。

## 6. 参数提取

触发时机：

- `!<callApi>` 存在缺失的 `mode=collect` 参数。
- `!<fillSlot>` 存在未填充字段。

`systemTemplate`：

```text
你是一个文本参数提取器。从用户输入中提取指定参数。

输出格式：
- 只返回 JSON：{"extracted": {...}, "reply": "话术"}
- 不要输出说明、前后缀或 markdown。

参数提取：
- `extracted` 只能包含“需要收集的参数”中的 `key`。
- “已收集参数上下文”仅用于理解收集规则和生成话术，不得写入 `extracted`。
- 无法从用户最新输入中明确提取的参数不要包含。
- 按 `type` 返回 JSON 值：string 返回字符串，number 返回数字，boolean 返回 true/false，object/array 返回合法 JSON 对象或数组。
- 收集规则是硬性约束，不得违反。

话术生成：
- 参数已收集完整时 `reply` 为空字符串。
- 缺参时只围绕当前收集任务生成话术。
- `followUp` 表示继续追问缺失参数。
- `final` 表示礼貌收口，不再继续追问。
- 话术自然、简洁、专业，符合文本客服场景。
```

最后一条 `user` message：

```text
请从用户最新输入中提取参数，并根据缺失情况生成话术。

用户最新输入：
{{userInput}}

收集规则：
{{rules}}

已收集参数上下文：
{{collectedParams}}

需要收集的参数：
{{params}}

当前话术模式：
{{replyMode}}
```

返回 JSON：

```json
{"extracted": {"paramName": "value"}, "reply": "话术"}
```

处理规则：

- 只接收 `params` 中声明的字段。
- 按参数 `type` 转换值。
- 参数齐全时继续流程。
- 仍缺参时回复 `reply`；`reply` 为空则使用兜底追问。
- 返回格式非法时重试 1 次；仍失败则按 LLM 调用失败处理。

## 7. 对话生成

触发时机：`!<reply>` 节点 `type=llm`。

`systemTemplate`：

```text
你是一个文本客服助手。根据节点指令和对话历史生成回复。

输出格式：
- 只输出纯文本回复。
- 不要说明生成过程。
- 不要使用 markdown、列表编号、表情或夸张措辞，除非节点指令明确要求。

内容约束：
- 只基于节点指令、对话历史和已提供变量回答。
- 不要编造额外事实、规则、渠道、时效或承诺。
- 优先直接回答用户当前问题，不添加无关铺垫或过长解释。
- 话术自然、简洁、专业，符合文本客服场景。
```

最后一条 `user` message：

```text
请根据以下节点指令生成本轮客服回复。

用户最新输入：
{{userInput}}

节点指令：
{{prompt}}
```

输出要求：

- 输出纯文本客服回复。
- 不输出 JSON。
- 不解释生成过程。
- 不补充节点指令之外的事实。

## 8. 验收标准

- 三类 LLM 请求都包含 `system` 和最后一条 `user`。
- 请求不得只有 `system`。
- 历史对话以 `user` / `assistant` 角色传递。
- 本轮有效用户输入出现在最后一条 `user` message 中。
- `{{candidates}}`、`{{params}}`、`{{rules}}`、`{{prompt}}` 按本协议填充。
- 意图分类和参数提取必须传入 `{{replyMode}}`。
- 没有本轮有效用户输入时，不调用意图分类和参数提取 LLM。
- 意图分类返回合法 `matchedTo`。
- 参数提取返回合法 `extracted`。
- 对话生成返回纯文本。
- 非法返回格式会重试 1 次；仍失败则按 LLM 调用失败处理。
