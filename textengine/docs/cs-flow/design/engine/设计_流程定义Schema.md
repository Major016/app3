# 设计 · 流程定义 Schema

## 1. 流程配置结构

流程资产由两层配置组成：

- **流程元数据**：流程名称、主/子流程类型、描述、机器人级别、业务域、操作人、操作时间等管理属性，存储在 `config/flow_metadata.json`。
- **流程 YAML**：可执行流程结构，存储在 `config/flows/{code}.yaml`，用于描述变量声明、节点和出边。

### 1.1 流程元数据 `config/flow_metadata.json`

```json
{
  "<filename>.yaml": {
    "code": "<流程编码>",
    "name": "<流程名称>",
    "type": "main | sub",
    "desc": "<描述>",
    "robotLevel": "智能客服 | 专属客服",
    "bizDomain": "<业务域>",
    "operator": "<操作人>",
    "updatedAt": "<更新时间>"
  }
}
```

**元数据约束**：

- `type` 取值 `main` / `sub`。主流程 / 子流程列表、子流程引用校验均以该元数据为准。
- `robotLevel` 主流程和子流程均可配置；未配置时默认值为 `智能客服`。
- `type=sub` 的子流程可配置 `robotLevel`，但运行时能力约束不以子流程自身配置为准；子流程执行时继承所属会话根主流程的机器人级别约束。
- `bizDomain` 用于流程管理展示和归类。

**运行时约束**：

- 会话的机器人级别以入口主流程的 `robotLevel` 为准。
- 主流程调用任意层级子流程时，该机器人级别约束对整条调用链持续生效。
- 涉及机器人级别限制的节点能力校验，必须基于"当前会话根主流程的 `robotLevel`"判断，而不能仅基于当前执行文件是否为主流程判断。

### 1.2 流程 YAML `config/flows/{code}.yaml`

```yaml
code: <流程编码>                # 必填，全局唯一，创建后不可修改

vendorParams:                  # 随路参数声明
  - name: <参数名>
    desc: <描述>
    type: string | number | boolean | object | array

nodes:                          # 节点列表
  - !<节点类型>
    # ...节点字段
```

**YAML 约束**：

- `code` 必填且不能为空字符串；在流程对象层面全局唯一，创建后不可修改
- `vendorParams.name` 在同一流程内唯一
- `vendorParams.type` 仅允许 `string`、`number`、`boolean`、`object`、`array`
- 主流程的 `vendorParams` 声明范围须覆盖其引用子流程的声明范围，否则主流程侧不得引用这些超范围参数

---

## 2. 节点类型（9 种）

所有节点共享字段：`code`（唯一标识）、`name`（显示名称）、`edges`（出边列表）。

**节点通用约束**：

- `nodes` 必须非空
- 每个流程必须有且仅有一个 `!<start>` 节点
- 所有节点 `code` 在流程内必须唯一,不能为空字符串
- 所有节点 `name` 必填,不能为空字符串
- 所有出边 `to` 必须指向已存在的节点 `code`
- 不允许节点引用不存在的 service、子流程或非法变量来源

### 2.1 起始节点 `!<start>`

流程入口，每个流程有且仅有一个。

```yaml
- !<start>
  code: <唯一标识>
  name: <显示名称>
  inputs:                           # 可选；声明流程入口接收的输入参数（运行时写入 slot 变量）
  - name: <参数名>
    desc: <描述>
    type: string | number | boolean | object | array
  edges:                           # 有且只有一条 direct 边
  - !<direct>
    to: <目标节点 code>
```

**约束**：
- 只能有一条出边，且必须是 `!<direct>`
- `type=main` 时，仅 `robotLevel=专属客服` 的主流程允许声明 `inputs`，用于接收上游 `!<escalate>` 透传的参数；智能客服主流程不得声明
- `type=sub` 时 `inputs.name` 节点内唯一；主流程和子流程的 `inputs.name` 在各自节点内都必须唯一

**节点执行流程**

```plantuml
@startuml
start
:进入 start 节点;
if (流程 type = sub ?) then (是)
  :将 subFlow 节点 inputsMapping
  传入的入参写入 slot 变量;
else (否)
endif
:执行唯一的 direct 出边;
:跳转到目标节点;
stop
@enduml
```

### 2.2 条件判断 `!<judgement>`

纯条件分支，不产生回复。

```yaml
- !<judgement>
  code: <唯一标识>
  name: <显示名称>
  edges:                           # 只能是 condition 类型，至少一条
  - !<condition>
    to: <目标节点 code>
    expression: <Aviator 表达式>
  - !<condition>
    to: <目标节点 code>
    expression: null               # 默认分支（始终为真）
```

**约束**：
- 出边只能是 `!<condition>`，至少一条
- `expression: null` 代表默认分支，最多一条，且**必须声明在 `edges` 列表的最后一项**

**节点执行流程**

```plantuml
@startuml
start
:进入 judgement 节点;
:按 edges 声明顺序遍历 condition 边;
while (还有未评估的 condition 边 ?) is (是)
  :取下一条 condition 边;
  if (expression = null 默认分支 ?) then (是)
    :命中默认分支,跳转到目标节点;
    stop
  else (否)
    if (Aviator 表达式评估为真 ?) then (是)
      :跳转到目标节点;
      stop
    else (否)
    endif
  endif
endwhile (否)
:无匹配且无默认边;
:转人工 (ERROR_TRANSFER_TO_HUMAN / JUDGEMENT_NO_MATCH);
stop
@enduml
```

### 2.3 回复 `!<reply>`

回复用户，无出边时作为终止节点。

```yaml
- !<reply>
  code: <唯一标识>
  name: <显示名称>
  type: config | llm               # config — 模板替换；llm — LLM 生成
  reply: <回复模板>                # type=config 时必填；支持 {{source.path}} 变量替换
  prompt: <LLM 指令>               # type=llm 时必填；支持 {{source.path}} 变量替换
  maxStayCount: <询问上限>         # 有出边时必填，默认 3
  edges:                           # 无出边 = 终止节点；有出边只能是 userSay 类型
  - !<userSay>
    to: <目标节点 code>
    label: <意图名称>
    examples:
    - <示例 1>
    - <示例 2>
```

**约束**：
- `type` 仅允许 `config` 或 `llm`
- `type=config` 时 `reply` 必填，`prompt` 应为空或忽略
- `type=llm` 时 `prompt` 必填,`reply` 应为空或忽略
- 有出边时,出边只能是 `!<userSay>`
- `!<userSay>.label` 必填,不能为空字符串
- `maxStayCount` 如配置,必须为正整数

**节点执行流程**

```plantuml
@startuml
start
:进入回复节点;

partition "① 渲染话术" {
  if (reply.type ?) then (config)
    :渲染模板: 将 {{变量}} 替换为实际值;
    if (变量缺失 ?) then (是)
      :转人工 (ERROR_TRANSFER_TO_HUMAN / TEMPLATE_RENDER_FAILED);
      stop
    else (否)
    endif
  else (llm)
    :调用大模型: 以 prompt 为指令生成回复;
    if (LLM 调用失败 ?) then (是)
      :自动重试仍失败 → 转人工 (ERROR_TRANSFER_TO_HUMAN / LLM_FAILED);
      stop
    else (否)
    endif
  endif
  :将回复文本发送给用户;
}

if (存在出边 ?) then (无出边)
  :会话结束 (COMPLETED);
  stop
else (有出边, 进入意图识别)
endif

:stayCount = 0;
while (stayCount ≤ maxStayCount ?) is (未超限)
  partition "② 等待输入" {
    :等待用户输入;

    if (本轮为最后一次机会 ?) then (是)
      :replyMode = final
      (要求 LLM 不再追问, 直接给出收尾话术);
    else (否)
      :replyMode = followUp
      (允许 LLM 追问以澄清意图);
    endif

    :组装 Prompt, 注入以下变量:
    history / userInput / candidates / replyMode;
    note right
      **LLM 意图分类 Prompt 变量说明**
      ① history    —— 最近 N 条对话记录
         (N 由"意图分类"场景的 historySize 配置决定, 非全量历史)
      ② userInput  —— 本轮用户输入
      ③ candidates —— 当前节点出边列表,
         每条包含意图标签(label)及示例话术(examples),
         LLM 从中匹配最接近的意图
      ④ replyMode  —— followUp = 可追问 / final = 必须收尾
      **LLM 配置**: 意图分类场景独立配置
      (model / template / temperature / historySize),
    end note
    :调用 LLM 执行意图分类;

    :LLM 返回 JSON:
    {matchedTo, reply};
    note right
      **LLM 意图分类返回字段说明**
      ① matchedTo —— 命中的目标节点 to 值
         (字符串, 未匹配时为空字符串)
      ② reply      —— 话术内容
         · 当 matchedTo 命中时忽略(直接跳转)
         · 未命中时作为追问/收尾话术返回用户
         · LLM 依据入参 replyMode 自行决定
           生成追问或收尾话术
      **格式约束**: 必须是合法 JSON 对象且字段齐全,
      否则视为格式异常
    end note

    if (返回格式异常 ?) then (是)
      :自动重试仍异常 → 转人工 (ERROR_TRANSFER_TO_HUMAN / LLM_FAILED);
      stop
    else (否)
    endif

    if (matchedTo 非空 ?) then (是, 意图匹配成功)
      :跳转至目标节点;
      stop
    else (否, 未匹配)
      if (replyMode = final ?) then (是)
        :发送收尾话术;
        :会话结束 (STAY_COUNT_EXCEEDED);
        stop
      else (否, followUp)
        :发送追问话术;
        :stayCount + 1;
      endif
    endif
  }
endwhile (超过询问上限)
:兜底: 发送默认收尾话术;
:会话结束 (STAY_COUNT_EXCEEDED);
stop
@enduml
```

### 2.4 调用 API `!<callApi>`

调用外部服务。

```yaml
- !<callApi>
  code: <唯一标识>
  name: <显示名称>
  service: <服务 code>              # 必填，须引用已存在的 API 服务 code
  exceptionHandling: transferToHuman | exitFlow  # 可选，API 最终失败后的处置方式，默认 transferToHuman
  exceptionReply: <异常话术>         # 必填；transferToHuman 时作为转人工兜底话术，exitFlow 时作为退出兜底话术
  params:
  - param: <参数名>
    mode: ref                      # ref — 从变量取值
    from:
      source: vendorParam | slot | svc
      path: <变量路径>
  - param: <参数名>
    mode: collect                  # collect — LLM 从用户输入提取
  - param: <参数名>
    mode: literal                  # literal — 固定值
    value: <固定值>
  collectPrompt: <收集提示语>      # 有 collect 参数时必填
  maxStayCount: <询问上限>         # 默认 3
  edges:                           # 只能是 condition 类型
  - !<condition>
    to: <目标节点 code>
    expression: <Aviator 表达式>
```

**参数模式**：

| 模式 | 行为 | 说明 |
|---|---|---|
| `ref` | 从变量取值 | 无需用户交互 |
| `collect` | LLM 从用户输入提取 | 提取结果写入 slot |
| `literal` | 直接传入固定值 | 无需用户交互 |

**约束**：
- `service` 必填,且必须能匹配到已存在的服务定义
- `exceptionHandling` 可选，默认 `transferToHuman`；仅允许 `transferToHuman`（转人工）或 `exitFlow`（退出流程）
- `exceptionReply` 必填且不能为空字符串，用于服务调用最终失败后的兜底话术
- `params` 中每个 `param` 名称在同一节点内唯一
- `mode=ref` 时必须配置 `from`
- `mode=literal` 时必须配置 `value`
- `mode=collect` 时不得配置 `from`
- 存在任一 `mode=collect` 参数时,`collectPrompt` 必填
- `edges` 只能是 `!<condition>`;默认分支最多一条,且必须声明在 `edges` 列表的最后一项
- `maxStayCount` 如配置,必须为正整数
- 服务定义中 `required=true` 的输入参数，必须在节点 `params` 中显式配置（mode 为 ref / literal / collect 均可），否则拒绝保存

**补充约束(重入)**：
- 对于包含 `collect` 参数的 `callApi` 节点,若同一会话中离开该节点后又再次进入,则视为"重入"
- 重入时先清空该节点自身 `params` 中所有 `mode=collect` 参数对应的 slot 值,再重新收集,不能沿用上一次采集结果
- 典型示例：用户在订单查询结果中表示"不是这笔""都不是这些订单"并要求重查时,重新进入查询节点前,应清空该查询节点上一次收集的 `payDate`，再重新询问

**节点执行流程**

```plantuml
@startuml
start
:进入 callApi 节点;
if (本次为重入 ?) then (是)
  :清空本节点 params 中全部
  mode=collect 参数对应的 slot 值;
else (否)
endif
:初始化询问计数 = 0;

while (存在未完成收集的 collect 参数 ?) is (是)
  partition "① 参数收集" {
    :组装 Prompt, 注入以下变量:
    history / userInput / rules / params / replyMode;
    note right
      **LLM 参数提取 Prompt 变量说明**
      ① history   —— 最近 N 条对话记录
         (N 由"参数提取"场景的 historySize 配置决定, 非全量历史)
      ② userInput —— 本轮用户输入(首轮为空)
      ③ rules     —— collect 参数的提取规则
      ④ params    —— 各参数当前已收集状态
      ⑤ replyMode —— followUp / final
      **LLM 配置**: 参数提取场景独立配置
      (model / template / temperature / historySize),
      **注意**: 即使首轮无用户输入,
      也必须调用 LLM, 不可跳过
    end note
    :调用 LLM 执行参数提取;
    :LLM 返回 JSON:
    {extracted, reply};
    note right
      **LLM 参数提取返回字段说明**
      ① extracted  —— 提取到的参数键值对(对象)
         · 形如 {"param_name": "value"}
         · 无法确定的参数不返回, 空值自动过滤
      ② reply      —— 话术内容
         · 参数已齐全时为空字符串
         · 有缺失时作为追问/收尾话术返回用户
         · LLM 依据入参 replyMode 自行决定
           生成追问或收尾话术
         · 为空时使用引擎默认兜底话术
      **格式约束**: 必须是合法 JSON 对象且 extracted
      为对象, 否则视为格式异常
    end note
    if (LLM 返回格式合法 ?) then (否)
      :自动重试;
      if (仍非法 ?) then (是)
        :转人工 (ERROR_TRANSFER_TO_HUMAN / LLM_FAILED);
        stop
      else (否)
      endif
    else (是)
    endif
    :将 extracted 中的键值对写入对应 slot;
  }
  if (仍有 collect 参数未收集到 ?) then (是)
    if (询问计数 >= maxStayCount ?) then (是)
      :以 replyMode=final 调用 LLM 生成收尾话术;
      :输出收尾话术, 终止流程 (STAY_COUNT_EXCEEDED);
      stop
    else (否)
      partition "② 等待输入" {
        :取 LLM 返回的追问话术 (replyMode=followUp) 回复用户;
        :询问计数 + 1;
        :等待用户下次输入;
      }
    endif
  else (否)
  endif
endwhile (否)

partition "③ 调用服务" {
  :按参数模式装配请求体(ref → 按 from 引用解析变量值 / literal → 取 value 固定值 / collect → 从 slot 取已收集的值);
  if (存在 required=true 且取值为 null 的参数 ?) then (是)
    :参数解析失败, 转人工 (ERROR_TRANSFER_TO_HUMAN / TEMPLATE_RENDER_FAILED);
    note right
      **required 参数校验**
      服务定义中 required=true 的入参,
      装配后仍为 null 视为解析失败:
      · ref → 变量路径解析失败或终端值为 null
      · literal → 配置缺失
      · collect → LLM 未提取到且非可选
      任一 required=true 参数为 null
      即视为参数装配失败, 直接转人工
      (不再自动重试调用外部服务)
    end note
    stop
  else (否)
  endif
  :调用外部服务;
  if (调用成功 ?) then (否)
    :输出 exceptionReply 兜底话术;
    if (exceptionHandling ?) then (exitFlow)
      :会话结束 (ERROR_EXIT_FLOW);
      stop
    else (transferToHuman, 默认)
      :异常转人工 (ERROR_TRANSFER_TO_HUMAN / SERVICE_FAILED);
      stop
    endif
  else (是)
  endif
  :以 service code 为 key
  将 input/output 写入 svc 变量;
  :按 edges 声明顺序遍历 condition 边(首个满足条件的边决定下一跳);
  if (命中某条边 ?) then (是)
    :跳转到目标节点;
    stop
  else (否)
    :无匹配且无默认边 → 转人工 (ERROR_TRANSFER_TO_HUMAN / CALL_API_NO_MATCH);
    stop
  endif
}
@enduml
```

### 2.5 收集参数 `!<fillSlot>`

通过 LLM 从用户输入提取参数，填充到会话变量。

```yaml
- !<fillSlot>
  code: <唯一标识>
  name: <显示名称>
  slots:                           # 必填且非空
  - name: <槽位名>
    desc: <描述>                   # 必填
    type: string | number          # 值类型
  collectPrompt: <收集提示语>
  maxStayCount: <询问上限>         # 默认 3
  edges:                           # 只能是 condition 类型
  - !<condition>
    to: <目标节点 code>
    expression: <Aviator 表达式>
```

**约束**：
- `slots` 必填且非空
- `slots.name` 在同一节点内唯一
- `slots.desc` 必填且不能为空字符串
- `collectPrompt` 的必填性以产品定义为准；若该节点要求显式收集提示,则应视为必填
- `edges` 只能是 `!<condition>`;默认分支最多一条,且必须声明在 `edges` 列表的最后一项
- `maxStayCount` 如配置,必须为正整数

**补充约束(重入)**：
- 若同一会话中离开该节点后又再次进入,则视为"重入"
- 重入时先清空该节点声明的全部 `slots`,再重新收集

**节点执行流程**

```plantuml
@startuml
start
:进入 fillSlot 节点;
if (本次为重入 ?) then (是)
  :清空本节点声明的全部 slots;
else (否)
endif
:初始化询问计数 = 0;

while (存在未填充槽位 ?) is (是)
  partition "① 槽位提取" {
    :组装 Prompt, 注入以下变量:
    history / userInput / rules / params / replyMode;
    note right
      **LLM 参数提取 Prompt 变量说明**
      ① history   —— 最近 N 条对话记录
         (N 由"参数提取"场景的 historySize 配置决定, 非全量历史)
      ② userInput —— 本轮用户输入(首轮为空)
      ③ rules     —— 槽位的提取规则
      ④ params    —— 各槽位当前已收集状态
      ⑤ replyMode —— followUp / final
      **LLM 配置**: 参数提取场景独立配置
      (model / template / temperature / historySize),
      **注意**: 即使首轮无用户输入,
      也必须调用 LLM, 不可跳过
    end note
    :调用 LLM 执行参数提取;
    :LLM 返回 JSON:
    {extracted, reply};
    note right
      **LLM 参数提取返回字段说明**
      ① extracted  —— 提取到的参数键值对(对象)
         · 形如 {"param_name": "value"}
         · 无法确定的参数不返回, 空值自动过滤
      ② reply      —— 话术内容
         · 参数已齐全时为空字符串
         · 有缺失时作为追问/收尾话术返回用户
         · LLM 依据入参 replyMode 自行决定
           生成追问或收尾话术
         · 为空时使用引擎默认兜底话术
      **格式约束**: 必须是合法 JSON 对象且 extracted
      为对象, 否则视为格式异常
    end note
    if (LLM 返回格式合法 ?) then (否)
      :自动重试;
      if (仍非法 ?) then (是)
        :转人工 (ERROR_TRANSFER_TO_HUMAN / LLM_FAILED);
        stop
      else (否)
      endif
    else (是)
    endif
    :将 extracted 中的键值对写入对应 slot;
  }
  if (仍有槽位未填充 ?) then (是)
    if (询问计数 >= maxStayCount ?) then (是)
      :以 replyMode=final 调用 LLM 生成收尾话术;
      :输出收尾话术, 终止流程 (STAY_COUNT_EXCEEDED);
      stop
    else (否)
      partition "② 等待输入" {
        :取 LLM 返回的追问话术 (replyMode=followUp) 回复用户;
        :询问计数 + 1;
        :等待用户下次输入;
      }
    endif
  else (否)
  endif
endwhile (否)

:按 edges 声明顺序遍历 condition 边(首个满足条件的边决定下一跳);
if (命中某条边 ?) then (是)
  :跳转到目标节点;
  stop
else (否)
  :转人工 (ERROR_TRANSFER_TO_HUMAN / FILL_SLOT_NO_MATCH);
  stop
endif
@enduml
```

### 2.6 子流程调用 `!<subFlow>`

```yaml
- !<subFlow>
  code: <唯一标识>
  name: <显示名称>
  subFlowCode: <子流程编码>        # 必填，须引用 type=sub 流程
  inputsMapping:
  - name: <子流程参数名>
    mode: ref
    from:
      source: vendorParam | slot | svc
      path: <变量路径>
  - name: <子流程参数名>
    mode: literal
    value: <固定值>
  edges:                           # 子流程返回后评估
  - !<condition>
    to: <目标节点 code>
    expression: null
```

**约束**：
- `subFlowCode` 必填,且必须能解析到已存在的 `type=sub` 流程
- 主子流程嵌套总层级最多 3 层,如"主流程 → 子流程 → 子流程";不允许出现第 4 层调用
- 因此,主流程可以调用子流程,子流程也可以继续调用子流程,但第 3 层子流程不得再继续调用新的子流程
- `inputsMapping.name` 必须与目标子流程 `!<start>.inputs` 对齐,不允许引用不存在的入参
- `inputsMapping` 中同名参数不允许重复赋值
- 子流程返回后评估的 `edges` 只能是 `!<condition>`;默认分支最多一条,且必须声明在 `edges` 列表的最后一项

**对话历史**：子流程执行期间的对话历史实时同步到主流程,两者共享同一份对话上下文。

**节点执行流程**

```plantuml
@startuml
start
:进入 subFlow 节点;
if (subFlowCode 对应的子流程存在 ?) then (否)
  :转人工 (ERROR_TRANSFER_TO_HUMAN / SUB_FLOW_NOT_FOUND);
  stop
else (是)
endif
:按 inputsMapping 解析入参
(ref → 变量 / literal → 固定值);
:创建子流程执行上下文
(vendorParam 共享; slot/svc 隔离);
:将入参写入子流程 slot 变量;
:进入子流程 start 节点;
:在子流程中驱动多轮对话
(对话历史与主流程共享);
if (子流程 FinishReason ?) then (COMPLETED)
  :按 outputs 取值;
  :按 slot.<subFlowCode>.<name>
  写回主流程 slot;
  :回到当前 subFlow 节点;
  :按 edges 顺序评估 condition 出边;
  if (命中某条边 ?) then (是)
    :跳转到目标节点;
    stop
  else (否)
    :转人工 (ERROR_TRANSFER_TO_HUMAN / FLOW_ERROR);
    stop
  endif
else (TRANSFER_TO_HUMAN / ESCALATE / STAY_COUNT_EXCEEDED / ERROR)
  :整个会话随子流程结束;
  :不返回变量给主流程;
  stop
endif
@enduml
```

### 2.7 子流程返回 `!<return>`

标记子流程完成，仅在子流程中使用。

```yaml
- !<return>
  code: <唯一标识>
  name: <显示名称>
  outputs:                          # 返回变量，写入主流程 slot
  - name: <返回变量名>               # 写回路径: slot.<subFlowCode>.<name>
    from:
      source: slot | svc
      path: <变量路径>
  edges: []                        # 无出边
```

**约束**：
- `outputs.name` 在同一节点内唯一
- 无出边;仅允许在 `type=sub` 的流程中使用

**变量返回说明**:
- 执行到 return 节点时,引擎按 outputs 逐条取值,写入主流程的 slot 变量,写回路径格式为 `slot.<subFlowCode>.<name>`
- 未在 outputs 中声明的子流程变量不会返回主流程
- 子流程若未经 return 节点而直接终止(如转人工),则整个会话结束,不返回变量

**节点执行流程**

```plantuml
@startuml
start
:进入 return 节点;
:按 outputs 逐条取值
(source=slot 或 svc; 解析 path);
if (变量解析失败 ?) then (是)
  :转人工 (ERROR_TRANSFER_TO_HUMAN / TEMPLATE_RENDER_FAILED);
  stop
else (否)
endif
:按 slot.<subFlowCode>.<name>
写回主流程 slot;
:标记子流程结束;
:返回到调用方 subFlow 节点;
stop
@enduml
```

### 2.8 转接人工 `!<transferToHuman>`

```yaml
- !<transferToHuman>
  code: <唯一标识>
  name: <显示名称>
  edges: []                        # 无出边，会话结束
  reply: <结束话术>                # 支持变量替换
  reason: <转人工原因>             # 可选
  params:                          # 可选，传递给人工的参数
  - name: <参数名>
    from:
      source: vendorParam | slot | svc
      path: <变量路径>
```

**约束**：
- `params` 中同名参数不允许重复赋值
- 无出边,会话结束

**节点执行流程**

```plantuml
@startuml
start
:进入 transferToHuman 节点;
:按 {{source.path}} 渲染 reply 话术;
if (模板变量解析失败 ?) then (是)
  :使用兜底话术;
else (否)
endif
if (配置了 params ?) then (是)
  :按 params 解析各参数值
  (ref → 变量来源.路径);
  :装配 transferParams 键值对;
else (否)
endif
:输出结束话术给用户;
:构造 FinishResult 返回调用方;
note right
  **transferToHuman 输出字段说明**
  返回给调用方的 FinishResult:
  ① reason         = TRANSFER_TO_HUMAN (枚举固定值)
  ② lastNodeId     —— 当前 transferToHuman 节点 ID
  ③ lastNodeName   —— 当前节点名称
  ④ transferReason —— 来自节点 reason 字段
     · 透传给人工工单备注, 说明转人工原因
     · 未配置时为 null
  ⑤ transferParams —— 来自节点 params 字段
     · 形如 { "<name>": <解析后的值>, ... }
     · 透传给调用方创建工单的参数
     · 未配置时为 null
  **简要逻辑**:
  渲染话术 → 解析参数 → 输出话术 → 封装 FinishResult
  → 会话结束 (无出边, 不再接收用户输入)
end note
:会话结束;
stop
@enduml
```

### 2.9 升级流程 `!<escalate>`

```yaml
- !<escalate>
  code: <唯一标识>
  name: <显示名称>
  edges: []                        # 无出边，会话结束
  reply: <结束话术>                # 支持变量替换
  targetFlow: <目标流程编码>       # 必填
  reason: <升级原因>               # 可选
  params:                          # 可选
  - name: <参数名>
    from:
      source: vendorParam | slot | svc
      path: <变量路径>
```

**约束**：
- `targetFlow` 必填
- `params` 中同名参数不允许重复赋值
- `params.name` 必须与目标主流程 `!<start>.inputs` 对齐，不允许传递目标流程未声明的入参
- 无出边,会话结束
- 智能客服会话允许使用 `!<escalate>` 升级到更高等级流程
- 专属客服会话不能使用 `!<escalate>`,只能通过 `!<transferToHuman>` 转接人工客服
- 该限制按"当前会话根主流程的 `robotLevel`"生效,而不是按当前执行文件类型生效
- 因此,如果某个专属客服主流程调用了包含 `!<escalate>` 节点的子流程,该子流程中的 `!<escalate>` 同样视为非法能力
- 为避免配置绕过,流程校验应检查:专属客服主流程可达的整条子流程调用链上,不得存在可执行的 `!<escalate>` 节点

**节点执行流程**

```plantuml
@startuml
start
:进入 escalate 节点;
if (targetFlow 对应的流程存在 ?) then (否)
  :转人工 (ERROR_TRANSFER_TO_HUMAN / ESCALATE_TARGET_NOT_FOUND);
  stop
else (是)
endif
:按 {{source.path}} 渲染 reply 话术;
if (模板变量解析失败 ?) then (是)
  :转人工 (ERROR_TRANSFER_TO_HUMAN / TEMPLATE_RENDER_FAILED);
  stop
else (否)
endif
if (配置了 params ?) then (是)
  :按 params 解析各参数值
  (ref → 变量来源.路径);
  :装配 escalateParams 键值对;
else (否)
endif
:输出结束话术给用户;
:构造 FinishResult 返回调用方;
note right
  **escalate 输出字段说明**
  返回给调用方的 FinishResult:
  ① reason             = ESCALATE (枚举固定值)
  ② lastNodeId         —— 当前 escalate 节点 ID
  ③ lastNodeName       —— 当前节点名称
  ④ escalateTargetFlow —— 来自节点 targetFlow 字段
     · 调用方据此发起新的多轮对话会话
  ⑤ escalateReason     —— 来自节点 reason 字段
     · 透传给下游, 说明升级原因
     · 未配置时为 null
  ⑥ escalateParams     —— 来自节点 params 字段
     · 形如 { "<name>": <解析后的值>, ... }
     · 透传给新会话, 作为上下文入参
     · 未配置时为 null
  **简要逻辑**:
  校验 targetFlow → 渲染话术 → 解析参数
  → 输出话术 → 封装 FinishResult
  → 当前会话结束, 由调用方基于 targetFlow 发起新会话
end note
:会话结束,由调用方发起新会话;
stop
@enduml
```

---

## 3. 边类型（3 种）

所有边共享字段：`to`（目标节点 code）、`label`（显示标签）。

### 3.1 直连边 `!<direct>`

无条件跳转。仅用于 `!<start>` 节点。

```yaml
- !<direct>
  to: <目标节点 code>
  label: <显示标签>
```

**边执行流程**

```plantuml
@startuml
start
:所在节点执行完毕,
开始评估 direct 边;
if (目标节点 to 存在 ?) then (否)
  :终止 (ERROR / NODE_NOT_FOUND);
  stop
else (是)
endif
:直接跳转至目标节点;
stop
@enduml
```

### 3.2 条件边 `!<condition>`

Aviator 表达式评估，`expression` 为空时作为默认分支。

```yaml
- !<condition>
  to: <目标节点 code>
  label: <显示标签>
  expression: <Aviator 表达式>     # null = 默认分支
```

**表达式约束**：
- `expression` 表达式中允许引用的根变量仅包括 `vendorParam`、`slot`、`svc`
- 非默认分支必须配置合法的 `expression` 表达式,并可被 Aviator 成功编译
- `expression: null` 代表默认分支(始终为真);同一节点的默认分支最多一条
- **默认分支(`expression: null`)必须声明在同一节点 `edges` 列表的最后一项**;若默认分支之后还存在其它 `!<condition>` 边,视为配置非法,静态校验必须报错
- 引擎按 `edges` 声明顺序逐条评估,首个表达式为真或命中默认分支的边决定下一跳;默认分支置于最后,保证其它分支优先匹配

**边执行流程**

```plantuml
@startuml
start
:所在节点执行完毕,
开始评估 condition 出边集合;
:按 edges 声明顺序取第一条未评估的边;
while (还有未评估的边 ?) is (是)
  if (expression 为 null ?) then (是, 默认分支)
    :命中默认分支;
    if (目标节点 to 存在 ?) then (否)
      :终止 (ERROR / NODE_NOT_FOUND);
      stop
    else (是)
    endif
    :跳转至目标节点;
    stop
  else (否, 具名分支)
    :注入 vendorParam / slot / svc;
    :Aviator 求值 expression;
    if (求值异常 ?) then (是)
      :转人工 (ERROR_TRANSFER_TO_HUMAN / CONDITION_EVAL_ERROR);
      stop
    else (否)
      if (结果为 true ?) then (是)
        if (目标节点 to 存在 ?) then (否)
          :终止 (ERROR / NODE_NOT_FOUND);
          stop
        else (是)
        endif
        :跳转至目标节点;
        stop
      else (否)
      endif
    endif
  endif
  :取下一条边;
endwhile (否)
:全部不命中且无默认分支;
:转人工 (ERROR_TRANSFER_TO_HUMAN / JUDGEMENT_NO_MATCH);
stop
@enduml
```

### 3.3 意图分类边 `!<userSay>`

LLM 对用户输入进行意图分类。

```yaml
- !<userSay>
  to: <目标节点 code>
  label: <意图名称>                # 必填,用于 LLM 意图分类
  examples:                        # 示例语句列表,辅助 LLM 判断
  - <示例 1>
  - <示例 2>
```

**约束**：
- `label` 必填,不能为空字符串(用作意图名称)

**意图分类行为**:
1. 引擎暂停,返回等待用户输入状态
2. 用户输入后,引擎将当前节点所有意图分类边的 label 和示例语句组装发给 LLM
3. LLM 返回匹配的目标节点或意图名
4. 匹配成功 → 跳转到目标节点并继续执行
5. 匹配失败 → 重试计数加 1,超过 `maxStayCount`(默认 3)则终止

**边执行流程**

```plantuml
@startuml
start
:所在节点已发出 reply 话术,
开始评估 userSay 出边集合;
note right
  userSay 边的求值触发时机:
  仅在 reply 节点发出话术、
  等待并接收到用户输入后。
end note

:聚合当前节点所有 userSay 边:
label + examples → candidates;

if (本轮为最后一次机会 ?) then (是)
  :replyMode = final
  (要求 LLM 不再追问, 直接给出收尾话术);
else (否)
  :replyMode = followUp
  (允许 LLM 追问以澄清意图);
endif

:组装 Prompt, 注入以下变量:
history / userInput / candidates / replyMode;
note right
  **LLM 意图分类 Prompt 变量说明**
  ① history    —— 最近 N 条对话记录
     (N 由"意图分类"场景的 historySize 配置决定, 非全量历史)
  ② userInput  —— 本轮用户输入
  ③ candidates —— 当前节点所有 userSay 出边聚合,
     每条包含意图标签(label)及示例话术(examples),
     LLM 从中匹配最接近的意图
  ④ replyMode  —— followUp = 可追问 / final = 必须收尾
  **LLM 配置**: 意图分类场景独立配置
  (model / template / temperature / historySize)
end note

:调用 LLM 执行意图分类;

:LLM 返回 JSON:
{matchedTo, reply};
note right
  **LLM 意图分类返回字段说明**
  ① matchedTo —— 命中的 userSay 边 to 值
     (字符串, 未匹配时为空字符串)
  ② reply      —— 话术内容
     · 当 matchedTo 命中时忽略(直接跳转)
     · 未命中时作为追问/收尾话术返回用户
     · LLM 依据入参 replyMode 自行决定
       生成追问或收尾话术
  **格式约束**: 必须是合法 JSON 对象且字段齐全,
  否则视为格式异常
end note

if (返回格式异常 ?) then (是)
  :自动重试仍异常 → 转人工 (ERROR_TRANSFER_TO_HUMAN / LLM_FAILED);
  stop
else (否)
endif

if (matchedTo 命中某条 userSay 边 ?) then (是, 意图匹配成功)
  if (目标节点 to 存在 ?) then (否)
    :终止 (ERROR / NODE_NOT_FOUND);
    stop
  else (是)
  endif
  :跳转至目标节点;
  stop
else (否, 未匹配)
  if (replyMode = final ?) then (是)
    :发送收尾话术;
    :会话结束 (STAY_COUNT_EXCEEDED);
    stop
  else (否, followUp)
    :发送追问话术;
    :stayCount + 1, 等待用户下次输入;
    stop
  endif
endif
@enduml
```

---

## 4. 节点与出边类型对应关系

| 节点类型 | 允许的出边类型 |
|---|---|
| start | direct（仅一条） |
| judgement | condition |
| reply | userSay 或无出边 |
| callApi | condition |
| fillSlot | condition |
| subFlow | condition 或无出边 |
| transferToHuman | 无出边 |
| escalate | 无出边 |
| return | 无出边 |

---

## 5. API 服务定义

```yaml
code: <服务唯一标识>             # 必填，全局唯一，r 前缀=读类服务，w 前缀=写类服务（驼峰命名）
desc: <服务描述>                 # 必填
appName: <应用标识>              # 必填，网关路由标识；完整调用地址 = http://<gateway>/<appName>/<url>
method: GET | POST               # 必填
url: <接口地址>                  # 必填
timeout: <超时毫秒>              # 默认 3000

input:                           # 入参列表
  - name: <参数名>
    type: string | number | boolean | array | object
    required: true | false
    desc: <描述>

output:                          # 出参列表
  - name: <字段名>
    type: string | number | boolean | array | object
    desc: <描述>
    items:                       # array 类型时
      type: object
      properties:
        - name: <字段名>
          type: <类型>
          desc: <描述>
    properties:                  # object 类型时
      - name: <字段名>
        type: <类型>
        desc: <描述>
```

**通用约束**：

- `required=true` 且取值为 `null` 的参数视为解析失败,走 callApi 转人工分支
- 超时以 `timeout` 为准,默认 3000ms
- 调用失败后引擎内置自动重试 1 次，仍失败则按节点 `exceptionHandling` 配置处置（`transferToHuman` 转人工 / `exitFlow` 退出流程），并使用必填 `exceptionReply` 作为兜底话术

---

## 6. 变量系统

### 6.1 变量类型

| 变量类型 | source 关键字 | 含义 |
|---|---|---|
| 随路参数 | `vendorParam` | 请求方调用会话接口时携带的外部业务参数 |
| 会话变量 | `slot` | 流程运行中收集/提取的数据 |
| 服务变量 | `svc` | API 服务调用产生的请求参数(`input`)与返回结果(`output`),按服务 code 组织 |

### 6.2 变量产生与更新

| 变量类型 | 产生/更新时机 |
|---|---|
| `vendorParam` | 创建会话时由请求方传入；仅允许请求方在后续轮次随请求增量更新；流程内部只读，不可写 |
| `slot` | ① `fillSlot.slots[].name` 提取后写入<br>② `callApi.collect[].name` 提取后写入<br>③ 子流程 `return.outputs[].name` 按 `slot.<子流程code>.<字段名>` 写回主流程 |
| `svc` | 每次 `callApi` 执行前后:<br>① `svc.<API服务code>.input.<字段名>` 写入入参快照<br>② `svc.<API服务code>.output.<字段名>` 写入响应字段 |

### 6.3 变量使用

在节点 `reply`、`transferToHuman.reply`、`escalate.reply`、`callApi.exceptionReply`、`fillSlot.collectPrompt`、`callApi.params` 等字段中,统一使用 `{{source.path}}` 进行变量插值。

| 变量类型 | 使用样例 |
|---|---|
| `vendorParam` | `{{vendorParam.字段名}}` |
| `slot` | `{{slot.字段名}}` `{{slot.子流程code.字段名}}` |
| `svc` | `{{svc.API服务code.output.字段名}}` |

---

## 7. LLM 能力

引擎在 `意图识别 / 信息提取 / 话术生成` 三个场景统一调度 LLM,三场景 `model / template / temperature / historySize` 独立配置,互不影响。配置由引擎内置,流程配置人员不直接编辑。

### 7.1 配置体系

引擎启动时加载(系统配置)，三场景各持有一份独立配置块:

```yaml
default:
  model: gpt-4o-mini
  temperature: 0
  historySize: 6
  timeout: 5000
  retry: 1
  
intentClassifier:                # 意图识别
  model: gpt-4o-mini
  temperature: 0
  historySize: 6
  timeout: 5000
  retry: 1
  template: |
    <system 指令; 含 {{history}} / {{userInput}} / {{candidates}} / {{replyMode}} 占位符>

paramExtractor:                  # 信息提取
  temperature: 0
  historySize: 6
  timeout: 5000
  retry: 1
  template: |
    <system 指令; 含 {{history}} / {{userInput}} / {{rules}} / {{params}} / {{replyMode}} 占位符>

llmReply:                 # 话术生成
  temperature: 0.3
  historySize: 6
  timeout: 5000
  retry: 1
  template: |
    <system 指令; 含 {{history}} / {{userInput}} / {{prompt}} 占位符>
```

**字段说明**:

| 字段 | 必填 | 默认 | 说明 |
|---|---|---|---|
| `model` | 否 |  | LLM 模型编码 |
| `temperature` | 否 | 分类/提取=0,生成=0.3 | LLM 温度 |
| `historySize` | 否 | 6 | `{{history}}` 截取最近对话条数 |
| `timeout` | 否 | 5000 | 单次调用超时(ms) |
| `retry` | 否 | 1 | 失败重试次数(不含首次) |
| `template` | 是 |  | Prompt 模板正文,以 `system` 角色发送 |

### 7.2 场景 1:意图识别 `INTENT_CLASSIFY`

**Prompt 占位符**:

| 占位符 | 说明 |
|---|---|
| `{{history}}` | 最近 `historySize` 条对话历史 |
| `{{userInput}}` | 本轮用户消息原文 |
| `{{candidates}}` | 候选 `userSay` 边列表,每项含 `label` / `to` / `examples` |
| `{{replyMode}}` | `followUp` / `final` |

**输出协议**(严格 JSON):

```json
{
  "matchedTo": "<命中 userSay 边目标节点 code,未命中为空字符串>",
  "reply": "<未命中时用作追问/收口话术;命中时可为空>"
}
```

### 7.3 场景 2:信息提取 `PARAM_EXTRACT`

**Prompt 占位符**:

| 占位符 | 说明 |
|---|---|
| `{{history}}` / `{{userInput}}` |  |
| `{{rules}}` | 节点 `collectPrompt` 经模板变量渲染后的文本 |
| `{{params}}` | 待提取参数列表,每项含 `name / desc / 收集状态` |
| `{{replyMode}}` | `followUp` / `final` |

**输出协议**(严格 JSON):

```json
{
  "extracted": {
    "<paramName>": "<值; 无法确定则不返回该键>"
  },
  "reply": "<话术; 无缺失时可为空>"
}
```

### 7.4 场景 3:话术生成 `REPLY_GENERATE`

**Prompt 占位符**:

| 占位符 | 说明 |
|---|---|
| `{{history}}` / `{{userInput}}` |  |
| `{{prompt}}` | 节点 `prompt` 字段经模板变量渲染后的文本 |

**输出协议**

```json
<纯文本回复>
```

## 8. 引擎执行结果与异常处理

### 8.1 StepResult

引擎每次执行返回 `StepResult`，当 `finished = true` 时携带结构化的结束信息 `finishResult`。

| 字段 | 类型 | 说明 |
|---|---|---|
| reply | String? | 本次回复内容 |
| needsInput | Boolean | 是否等待用户输入 |
| finished | Boolean | 会话是否结束 |
| waitingForIntent | Boolean | 是否等待意图分类 |
| finishResult | FinishResult? | 结束信息，仅 finished=true 时存在 |

### 8.2 FinishResult

| 字段 | 类型 | 说明 |
|---|---|---|
| reason | FinishReason | 结束原因枚举 |
| lastNodeId | String | 结束时所在的节点 ID |
| lastNodeName | String | 结束时所在的节点名称 |
| transferParams | Map? | 转人工时传递给人工的参数，仅 reason=TRANSFER_TO_HUMAN 时存在 |
| transferReason | String? | 转人工原因，reason=TRANSFER_TO_HUMAN 或 ERROR_TRANSFER_TO_HUMAN 时存在 |
| escalateTargetFlow | String? | 升级目标流程编码，仅 reason=ESCALATE 时存在 |
| escalateReason | String? | 升级原因，仅 reason=ESCALATE 时存在 |
| escalateParams | Map? | 升级时传递的参数，仅 reason=ESCALATE 时存在 |
| errorType | String? | 异常类型，reason=ERROR/ERROR_TRANSFER_TO_HUMAN/ERROR_EXIT_FLOW 时存在 |
| errorMessage | String? | 异常描述，reason=ERROR/ERROR_TRANSFER_TO_HUMAN/ERROR_EXIT_FLOW 时存在 |

### 8.3 FinishReason 枚举

| 值 | 说明 | 典型场景 |
|---|---|---|
| `COMPLETED` | 流程正常走完 | reply 终止节点（无出边）、return 节点 |
| `TRANSFER_TO_HUMAN` | 转接人工（业务） | transferToHuman 节点 |
| `ESCALATE` | 升级流程 | escalate 节点 |
| `STAY_COUNT_EXCEEDED` | 收集/询问超限 | 意图分类、参数收集、槽位填充超过 maxStayCount |
| `SESSION_TIMEOUT` | 会话超时关闭 | 会话长时间无交互，超过超时阈值 |
| `ERROR` | 引擎异常终止 | 节点不存在等无法恢复的结构性异常 |
| `ERROR_TRANSFER_TO_HUMAN` | 异常 → 转人工 | LLM 失败、模板解析失败、条件无匹配、API 失败（exceptionHandling=transferToHuman） |
| `ERROR_EXIT_FLOW` | 异常 → 退出流程 | API 失败（exceptionHandling=exitFlow） |
| `USER_CLOSED` | 用户主动关闭 | 用户主动结束会话（前端调用关闭接口） |

### 8.4 异常处理汇总

引擎异常处理分为**系统异常**和**收集超限**两类，适用于所有节点。

#### 系统异常

| 异常类型 | 涉及节点 | 处理 | FinishReason | flowErrorType |
|---|---|---|---|---|
| LLM 调用异常（接口异常、超时、返回格式不对） | reply(type=llm)、reply.userSay、callApi、fillSlot | 自动重试 1 次，仍失败 → 转人工 | `ERROR_TRANSFER_TO_HUMAN` | `LLM_FAILED` |
| API 调用超时或失败 | callApi | 自动重试 1 次，仍失败 → 按节点 `exceptionHandling` 配置处置 | `exceptionHandling=transferToHuman` → `ERROR_TRANSFER_TO_HUMAN`；`exceptionHandling=exitFlow` → `ERROR_EXIT_FLOW` | `SERVICE_FAILED` |
| 模板变量解析失败 | reply、transferToHuman、escalate | 直接转人工 | `ERROR_TRANSFER_TO_HUMAN` | `TEMPLATE_RENDER_FAILED` |
| 条件边无匹配且无默认边 | judgement | 直接转人工 | `ERROR_TRANSFER_TO_HUMAN` | `JUDGEMENT_NO_MATCH` |
| 条件边无匹配且无默认边 | callApi | 直接转人工 | `ERROR_TRANSFER_TO_HUMAN` | `CALL_API_NO_MATCH` |
| 条件边无匹配且无默认边 | fillSlot | 直接转人工 | `ERROR_TRANSFER_TO_HUMAN` | `FILL_SLOT_NO_MATCH` |
| 子流程返回后条件边无匹配且无默认边 | subFlow | 直接转人工 | `ERROR_TRANSFER_TO_HUMAN` | `FLOW_ERROR` |
| 子流程或目标流程不存在 | subFlow、escalate | 直接转人工 | `ERROR_TRANSFER_TO_HUMAN` | `SUB_FLOW_NOT_FOUND` / `ESCALATE_TARGET_NOT_FOUND` |
| 节点跳转目标不存在 | 所有节点 | 直接终止 | `ERROR` | `FLOW_ERROR` |
| 条件表达式求值异常（类型不匹配、属性不存在、语法错误等） | judgement、callApi、fillSlot、subFlow 的 condition 出边 | 直接转人工 | `ERROR_TRANSFER_TO_HUMAN` | `CONDITION_EVAL_ERROR` |

#### 收集超限

需要用户交互的节点内维护询问计数，连续超过 maxStayCount（默认 3）次仍无法推进时，输出兜底话术并终止流程，FinishReason 为 `STAY_COUNT_EXCEEDED`。

| 节点 | 超限场景 |
|---|---|
| reply | 多次未能识别用户意图 |
| callApi | 多次未能收集到必要参数 |
| fillSlot | 多次未能提取到槽位值 |

### 8.5 调试日志写入要求

所有系统异常必须同时：

1. **写入会话调试日志**（DebugLog，类型 `ERROR`），包含异常类型与描述，确保前端执行轨迹和会话 MD 日志可见；
2. **通过 FinishResult 返回**：通过 `errorType` / `errorMessage` 字段返回给调用方。

---

## 9. 完整场景示例

### 9.1 主流程 `vasRefundMain`

**流程元数据** `config/flow_metadata.json`:

```json
{
  "vasRefundMain.yaml": {
    "code": "vasRefundMain",
    "name": "会员退款",
    "type": "main",
    "desc": "用户要求退会员订单时执行;引导用户确认订单、评估可退性、完成退款或升级",
    "robotLevel": "智能客服",
    "bizDomain": "增值",
    "operator": "admin",
    "updatedAt": "2026-04-29 10:00:00"
  }
}
```

**流程 YAML** `config/flows/vasRefundMain.yaml`:

```yaml
code: vasRefundMain

vendorParams:
  - name: uid
    desc: 用户 ID
    type: string
  - name: isLoggedIn
    desc: 登录状态,1 已登录,0 未登录
    type: string
  - name: user_info
    desc: 用户基础信息
    type: object

nodes:
  # ===== 起始节点 =====
  - !<start>
    code: start
    name: 会员退款入口
    edges:
      - !<direct>
        to: check_login
        label: 进入流程

  # ===== 条件判断:登录校验 =====
  - !<judgement>
    code: check_login
    name: 判断登录状态
    edges:
      - !<condition>
        to: welcome_logged_in
        label: 已登录
        expression: vendorParam.isLoggedIn == '1'
      - !<condition>
        to: transfer_not_logged_in
        label: 未登录兜底
        expression: null

  # ===== 回复 (LLM 生成) + 意图分类边 =====
  - !<reply>
    code: welcome_logged_in
    name: 欢迎并询问退款意图
    type: llm
    prompt: >-
      用户 {{vendorParam.user_info.name}} 已登录,想办理会员退款。
      请用一句话确认"是否要开始退款"并引导用户确认。
    maxStayCount: 3
    edges:
      - !<userSay>
        to: query_order_sub
        label: 用户确认退款
        examples:
          - 是的,我要退款
          - 帮我退
          - 继续吧
      - !<userSay>
        to: transfer_other_question
        label: 用户有其他退款问题
        examples:
          - 我有其他问题
          - 想咨询一下不退
          - 退款流程怎么走

  # ===== 子流程调用:查询并选择订单 =====
  - !<subFlow>
    code: query_order_sub
    name: 查询并选择退款订单
    subFlowCode: vasQueryOrder
    inputsMapping:
      - name: uid
        mode: ref
        from:
          source: vendorParam
          path: uid
      - name: bizDomain
        mode: literal
        value: 增值
    edges:
      - !<condition>
        to: check_refundable
        label: 已选定订单
        expression: slot.vasQueryOrder.selected_order != nil
      - !<condition>
        to: transfer_no_order
        label: 未选到订单兜底
        expression: null

  # ===== 调用 API:评估可退性 (仅 ref/literal,无 collect) =====
  - !<callApi>
    code: check_refundable
    name: 评估订单是否可退
    service: rVasRefundEligibility
    exceptionHandling: transferToHuman
    exceptionReply: 系统繁忙，无法评估退款资格，将为您转接人工客服。
    params:
      - param: uid
        mode: ref
        from:
          source: vendorParam
          path: uid
      - param: order_no
        mode: ref
        from:
          source: slot
          path: vasQueryOrder.selected_order.orderNo
      - param: channel
        mode: literal
        value: online_bot
    edges:
      - !<condition>
        to: confirm_refund
        label: 可无忧退
        expression: svc.rVasRefundEligibility.output.refundable == true
      - !<condition>
        to: collect_refund_reason
        label: 需说明原因后人工评估
        expression: svc.rVasRefundEligibility.output.refundable == false

  # ===== 回复 (模板替换) + 意图分类边 =====
  - !<reply>
    code: confirm_refund
    name: 告知可退并请确认
    type: config
    reply: >-
      经核实,您的订单<b>{{slot.vasQueryOrder.selected_order.productName}}</b>
      符合无忧退条件,可退金额为
      <b>{{svc.rVasRefundEligibility.output.refund_amount}}</b> 元,是否确认办理?
    maxStayCount: 3
    edges:
      - !<userSay>
        to: submit_refund
        label: 用户确认退款
        examples:
          - 确认
          - 同意退款
          - 可以
      - !<userSay>
        to: escalate_full_refund
        label: 用户要求全额退款
        examples:
          - 我要全额退
          - 必须退全款

  # ===== 槽位收集:退款原因 =====
  - !<fillSlot>
    code: collect_refund_reason
    name: 收集退款原因
    slots:
      - name: refund_reason
        desc: 用户提出退款的具体原因
        type: string
      - name: contact_phone
        desc: 用户留下的联系电话,用于人工回访
        type: string
    collectPrompt: >-
      本订单不符合无忧退条件,请收集用户的退款原因(refund_reason)
      以及方便回访的联系电话(contact_phone)。
    maxStayCount: 3
    edges:
      - !<condition>
        to: transfer_manual_review
        label: 转人工审核
        expression: null

  # ===== 调用 API:提交退款 (含 collect 参数) =====
  - !<callApi>
    code: submit_refund
    name: 提交退款申请
    service: wVasSubmitRefund
    exceptionHandling: transferToHuman
    exceptionReply: 退款提交失败，将为您转接人工客服处理。
    params:
      - param: uid
        mode: ref
        from:
          source: vendorParam
          path: uid
      - param: order_no
        mode: ref
        from:
          source: slot
          path: vasQueryOrder.selected_order.orderNo
      - param: refund_amount
        mode: ref
        from:
          source: svc
          path: rVasRefundEligibility.output.refund_amount
      - param: verify_code
        mode: collect
      - param: source
        mode: literal
        value: chatbot
    collectPrompt: >-
      为了完成退款,请用户提供手机收到的 6 位短信验证码(verify_code)。
    maxStayCount: 3
    edges:
      - !<condition>
        to: refund_done
        label: 提交成功
        expression: svc.wVasSubmitRefund.output.success == true
      - !<condition>
        to: transfer_submit_failed
        label: 提交失败转人工
        expression: null

  # ===== 回复 (无出边 = 终止节点,COMPLETED) =====
  - !<reply>
    code: refund_done
    name: 退款受理成功
    type: config
    reply: >-
      退款申请已受理,预计 <b>1-3 个工作日</b>原路退回。
      退款单号:{{svc.wVasSubmitRefund.output.refund_no}}。

  # ===== 升级流程:全额退款走另一条流程 =====
  - !<escalate>
    code: escalate_full_refund
    name: 升级全额退款流程
    reply: 已为您转接全额退款专属流程,请稍候。
    targetFlow: vasFullRefundMain
    reason: 用户坚持要求全额退款
    params:
      - name: uid
        from:
          source: vendorParam
          path: uid
      - name: order_no
        from:
          source: slot
          path: vasQueryOrder.selected_order.orderNo
      - name: refund_amount
        from:
          source: svc
          path: rVasRefundEligibility.output.refund_amount

  # ===== 转人工:多种兜底出口 =====
  - !<transferToHuman>
    code: transfer_not_logged_in
    name: 未登录转人工
    reply: 检测到您尚未登录,已为您转接人工客服协助处理。
    reason: 未登录

  - !<transferToHuman>
    code: transfer_no_order
    name: 未选到订单转人工
    reply: 暂未找到您要退款的订单,已为您转接人工客服核实。
    reason: 未选到订单

  - !<transferToHuman>
    code: transfer_other_question
    name: 其他退款问题转人工
    reply: 为您转接人工客服解答其他退款问题。
    reason: 用户有其他退款问题

  - !<transferToHuman>
    code: transfer_manual_review
    name: 人工审核退款
    reply: 已收到您的退款原因,稍后人工客服会与您联系。
    reason: 需人工审核
    params:
      - name: uid
        from:
          source: vendorParam
          path: uid
      - name: order_no
        from:
          source: slot
          path: vasQueryOrder.selected_order.orderNo
      - name: refund_reason
        from:
          source: slot
          path: refund_reason
      - name: contact_phone
        from:
          source: slot
          path: contact_phone

  - !<transferToHuman>
    code: transfer_submit_failed
    name: 提交退款失败转人工
    reply: 退款提交失败,已为您转接人工客服协助处理。
    reason: 退款提交失败
```

### 9.2 关联 API 服务 `rVasRefundEligibility`

`config/services/rVasRefundEligibility.yaml`

```yaml
code: rVasRefundEligibility
desc: 判断订单是否符合无忧退条件,并返回可退金额
appName: vas-refund-svc
method: POST
url: /vas/refund/eligibility
timeout: 3000

input:
  - name: uid
    type: string
    required: true
    desc: 用户 ID
  - name: order_no
    type: string
    required: true
    desc: 订单号
  - name: channel
    type: string
    required: false
    desc: 渠道标识

output:
  - name: refundable
    type: boolean
    desc: 是否可无忧退
  - name: refund_amount
    type: number
    desc: 可退金额,单位元
  - name: reject_reason
    type: string
    desc: 不可退时的原因
```

### 9.3 场景测试

```yaml
- name: 已登录 + 年卡可无忧退
  default: true
  desc: 已登录用户,1 笔年卡订单,后端判定可无忧退
  message: 我要退款
  vendorParams:
    uid: test_user_001
    isLoggedIn: "1"
    user_info:
      name: 小禾
      level: 3
  mocks:
    rVasOrderList:
      code: 0
      count: 1
      order_list:
        - orderNo: ord-100
          productName: 年卡会员
          payAmount: 220
          payDate: "2025-09-01"
          renewalStatus: NONE
    rVasRefundEligibility:
      refundable: true
      refund_amount: 180
    wVasSubmitRefund:
      success: true
      refund_no: RF202604220001

- name: 子流程测试 + startInputs 传参
  desc: 测试子流程 start.inputs 接收入参，或专属客服主流程承接升级参数
  message: 我要退款
  vendorParams:
    uid: test_user_002
    isLoggedIn: "1"
  startInputs:
    caseId: case-001
    sourceFlow: smartServiceMain
  mocks:
    rVasOrderList:
      code: 0
      count: 1
      order_list:
        - orderNo: ord-200
          productName: 月卡会员
          payAmount: 30
          payDate: "2026-03-15"
          renewalStatus: NONE

- name: 订单查询 API 异常
  desc: mock 值为非对象时模拟服务调用异常，验证 exceptionHandling 链路
  message: 我想退款
  vendorParams:
    uid: test_user_api_error
    isLoggedIn: "1"
  mocks:
    rVasOrderList: "__MOCK_SERVICE_EXCEPTION__"
```

**场景字段说明**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 场景名称，同一流程内唯一 |
| `desc` | string | 否 | 场景描述 |
| `default` | boolean | 否 | 是否为默认场景，每个流程至多一个 |
| `message` | string | 否 | 首条用户消息，创建会话后自动发送 |
| `vendorParams` | map\<string, any\> | 否 | 随路参数 |
| `startInputs` | map\<string, any\> | 否 | 流程入口入参；用于测试子流程 `start.inputs` 或专属客服主流程承接升级参数；创建会话时写入 `slotVars` |
| `mocks` | map\<string, any\> | 否 | key = 服务 code，value 为对象时作为正常服务返回；value 为非对象时模拟服务调用异常（如 `"__MOCK_SERVICE_EXCEPTION__"`），用于验证 `SERVICE_FAILED` 异常链路 |

