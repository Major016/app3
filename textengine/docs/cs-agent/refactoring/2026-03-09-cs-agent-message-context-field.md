# cs_agent_message 表 context 字段重构方案

## 基本信息
- **JIRA**: [待补充]
- **负责人**: [待补充]
- **计划时间**: 2026-03-09 ~ 2026-03-16
- **目标版本**: [待补充]
- **重构类型**: 代码清理 / 功能完善

## 重构目标

### 当前问题

1. **问题1: context 字段设计完整但实现缺失**
   - **现象**: 所有对话消息的 `context` 字段都是 NULL
   - **影响**: 丢失了 LLM 参数（stream、temperature、max_tokens）等重要数据，无法追溯对话时使用的模型配置
   - **严重程度**: 中

2. **问题2: 数据追溯能力缺失**
   - **现象**: 无法从历史数据中查询某次对话使用的 LLM 参数配置
   - **影响**:
     - 问题排查困难：无法确认问题对话时使用的参数配置
     - 性能分析受限：无法统计不同参数配置的效果差异
     - A/B 测试无法进行：无法对比不同 temperature 值的输出质量
   - **严重程度**: 中

3. **问题3: 代码实现与设计规范不一致**
   - **现象**: 实体类中有详细的 context 字段使用规范注释，但实际代码未实现
   - **影响**: 代码可维护性下降，新开发者可能困惑为何设计与实现不一致
   - **严重程度**: 低

### 期望目标

1. **目标1: 完整记录 LLM 参数**
   - **具体目标**: 在每条对话消息中记录 `stream`、`temperature`、`max_tokens` 三个参数
   - **衡量标准**:
     - 新插入的消息 context 字段不为 NULL
     - context 字段包含完整的 llm_params 结构
     - 数据格式符合设计规范（JSON 格式）

2. **目标2: 支持数据追溯和分析**
   - **具体目标**: 能够通过 SQL 查询分析不同参数配置的使用情况
   - **衡量标准**:
     - 可以查询某个时间段内使用的 temperature 分布
     - 可以统计流式/非流式对话的比例
     - 可以关联 max_tokens 与对话质量的关系

3. **目标3: 代码实现与设计规范一致**
   - **具体目标**: 代码实现完全符合实体类注释中的设计规范
   - **衡量标准**:
     - 代码审查通过
     - 集成测试覆盖 context 字段的完整流程
     - 文档更新完整

## 重构范围

### 影响模块

- **核心模块**: textengine-agent-cs
- **相关模块**: textengine-common（Context 类）
- **不涉及模块**: textengine-feignclient、textengine

### 影响文件（预估）

- **修改**: 2 个文件
  - `CsAgentRobotExecutor.java` - 添加 context 字段赋值逻辑
  - `CsAgentRobotExecutorTest.java` - 添加集成测试（如果存在）
- **新增**: 0 个文件
- **删除**: 0 个文件
- **代码行数变化**: +30 行（净增约 30 行）

### 影响范围评估

| 维度 | 影响程度 | 说明 |
|------|---------|------|
| 代码变更 | 小 | 仅修改 1 个方法，添加约 30 行代码 |
| 数据库变更 | 无 | context 字段已存在，无需 DDL 变更 |
| 配置变更 | 无 | 无需修改配置文件 |
| API 兼容性 | 兼容 | 不影响任何外部接口 |
| 依赖变更 | 无 | 无需引入新依赖 |

## 技术方案

### 架构变更

**重构前**:
```
CsAgentRobotExecutor.publishConversationMessage()
    ↓
构建 CsAgentMessage（缺少 context 字段）
    ↓
eventPublisher.publishMessage()
    ↓
数据库: context = NULL
```

**重构后**:
```
CsAgentRobotExecutor.publishConversationMessage()
    ↓
从 Context 和 CsAgentProperties 提取 LLM 参数
    ↓
构建 JSON 格式的 context 字符串
    ↓
构建 CsAgentMessage（包含 context 字段）
    ↓
eventPublisher.publishMessage()
    ↓
数据库: context = {"llm_params": {...}}
```

### 关键设计

#### 设计1: context 字段内容结构

**目的**: 定义清晰的 JSON 结构，便于后续查询和扩展

**实现方式**:
```json
{
  "llm_params": {
    "stream": false,
    "temperature": 1.3,
    "max_tokens": 2000
  }
}
```

**优势**:
- 结构清晰，易于理解
- 使用 JSON 类型，支持 MySQL 的 JSON 函数查询
- 预留扩展空间（未来可添加 client_info、experiment 等）

**权衡**:
- 存储空间略有增加（约 100 字节/条）
- 需要序列化/反序列化开销（可忽略）

#### 设计2: 数据来源策略

**目的**: 确定 LLM 参数的获取来源

**实现方式**:
```java
// 1. stream 参数：从 Context 对象获取
Boolean stream = context.getStream();

// 2. temperature 和 max_tokens：从配置中获取
Double temperature = csAgentProperties.getLlm().getTemperature();
Integer maxTokens = csAgentProperties.getLlm().getMaxTokens();
```

**优势**:
- 数据来源明确，易于维护
- 配置参数支持动态更新（@DynamicValue）
- 记录的是实际使用的参数值

**权衡**:
- 如果未来支持请求级别的参数覆盖，需要调整获取逻辑

### 代码示例

**重构前**（问题代码 - CsAgentRobotExecutor.java:656-666）:
```java
CsAgentMessage message = CsAgentMessage.builder()
        .messageId(context.getMessageId())
        .sessionId(context.getSessionId())
        .userId(userId)
        .level(level.name())
        .skillName(currentSkill)
        .userMessage(userMessage)
        .aiResponse(aiResponse)
        .createdBy("SYSTEM")
        .updatedBy("SYSTEM")
        .build();  // ❌ 缺少 .context(...) 调用
```

**重构后**（改进代码）:
```java
// 构建 context JSON
String contextJson = buildContextJson(context);

CsAgentMessage message = CsAgentMessage.builder()
        .messageId(context.getMessageId())
        .sessionId(context.getSessionId())
        .userId(userId)
        .level(level.name())
        .skillName(currentSkill)
        .userMessage(userMessage)
        .aiResponse(aiResponse)
        .context(contextJson)  // ✅ 添加 context 字段
        .createdBy("SYSTEM")
        .updatedBy("SYSTEM")
        .build();

// 新增辅助方法
private String buildContextJson(Context context) {
    JSONObject contextObj = new JSONObject();

    // 构建 llm_params
    JSONObject llmParams = new JSONObject();
    llmParams.put("stream", context.getStream());
    llmParams.put("temperature", csAgentProperties.getLlm().getTemperature());
    llmParams.put("max_tokens", csAgentProperties.getLlm().getMaxTokens());

    contextObj.put("llm_params", llmParams);

    return contextObj.toJSONString();
}
```

## 实施计划

### 阶段划分

#### 阶段 1: 代码实现（1 天）

**目标**: 完成 context 字段的赋值逻辑

**任务**:
- [ ] 在 `CsAgentRobotExecutor` 中添加 `buildContextJson()` 方法
- [ ] 修改 `publishConversationMessage()` 方法，添加 context 字段赋值
- [ ] 本地测试验证 context 字段正确写入

**产出**:
- 修改后的 `CsAgentRobotExecutor.java`
- 本地测试通过

**验证标准**:
- 代码编译通过
- 本地启动应用，发送测试消息，数据库中 context 字段不为 NULL
- context 字段内容符合 JSON 格式规范

---

#### 阶段 2: 测试验证（0.5 天）

**目标**: 确保功能正确且无回归

**任务**:
- [ ] 编写单元测试（测试 `buildContextJson()` 方法）
- [ ] 编写集成测试（测试完整的消息发布流程）
- [ ] 执行回归测试（确保现有功能无影响）

**产出**:
- 单元测试用例
- 集成测试用例
- 测试报告

**验证标准**:
- 单元测试覆盖率 > 90%
- 集成测试通过
- 所有现有测试用例通过

---

#### 阶段 3: 代码审查与部署（0.5 天）

**目标**: 代码审查通过并部署到测试环境

**任务**:
- [ ] 提交代码审查
- [ ] 根据审查意见修改代码
- [ ] 部署到测试环境
- [ ] 测试环境验证

**产出**:
- 代码审查通过
- 测试环境部署成功
- 测试环境验证报告

**验证标准**:
- 代码审查无阻塞性问题
- 测试环境功能正常
- context 字段数据正确

---

### 时间规划

| 阶段 | 计划时间 | 关键里程碑 |
|------|---------|-----------|
| 阶段1 | 1天 | 代码实现完成 |
| 阶段2 | 0.5天 | 测试验证完成 |
| 阶段3 | 0.5天 | 代码审查通过，测试环境部署 |
| **总计** | **2天** | **重构完成** |

### 人力安排

| 角色 | 人员 | 职责 |
|------|------|------|
| 负责人 | [待补充] | 整体协调、代码实现 |
| 开发 | [待补充] | 代码实现、单元测试 |
| 测试 | [待补充] | 集成测试、回归测试 |
| 审查 | [待补充] | 代码审查 |

## 风险评估

| 风险 | 概率 | 影响 | 缓解措施 |
|------|------|------|---------|
| 功能回归 | 低 | 中 | 仅添加字段赋值，不修改现有逻辑；完整的回归测试 |
| 性能下降 | 低 | 低 | JSON 序列化开销可忽略（< 1ms）；异步保存不阻塞主流程 |
| 配置参数获取失败 | 低 | 中 | 配置有默认值；添加空值检查和日志 |
| JSON 格式错误 | 低 | 低 | 使用成熟的 FastJSON 库；单元测试覆盖 |
| 数据库存储失败 | 极低 | 低 | context 字段允许 NULL；异常不影响主流程 |

## 回滚方案

### 回滚策略

- **回滚触发条件**:
  - 错误率 > 1%
  - 消息保存失败率 > 5%
  - 功能不可用

- **回滚方式**:
  - **代码回滚**: 切换到备份分支 `backup/cs-agent-message-context-before-refactor`
  - **配置回滚**: 无需配置回滚（未修改配置）
  - **数据回滚**: 无需数据回滚（context 字段允许 NULL）

- **回滚时间**: < 5 分钟

### 备份计划

- **代码备份**: 在重构前创建备份分支
  ```bash
  git checkout -b backup/cs-agent-message-context-before-refactor
  git push origin backup/cs-agent-message-context-before-refactor
  ```
- **配置备份**: 无需备份（未修改配置）
- **数据备份**: 无需备份（仅添加字段值，不修改表结构）

### 回滚影响

- **回滚后影响**: context 字段恢复为 NULL，不影响现有功能
- **数据一致性**: 回滚前已写入的 context 数据保留，不影响系统运行

## 验证标准

### 功能验证

- [ ] context 字段不为 NULL
- [ ] context 字段包含 llm_params 结构
- [ ] llm_params 包含 stream、temperature、max_tokens 三个字段
- [ ] 字段值与实际配置一致
- [ ] JSON 格式正确，可被 MySQL JSON 函数解析
- [ ] 所有现有功能正常（无回归）

### 性能验证

| 指标 | 重构前 | 目标 | 验证方式 |
|------|--------|------|---------|
| 消息发布耗时 | ~5ms | < 10ms | 性能测试 |
| JSON 序列化耗时 | N/A | < 1ms | 单元测试 |
| 数据库写入成功率 | 99.9% | > 99.9% | 监控数据 |
| 内存使用 | N/A | 增加 < 1MB | 监控数据 |

### 代码质量验证

- [ ] 代码重复率 < 5%
- [ ] 单元测试覆盖率 > 90%
- [ ] 集成测试通过
- [ ] Sonar 无严重问题
- [ ] 代码审查通过

### 数据验证

**验证 SQL**:
```sql
-- 1. 验证 context 字段不为 NULL
SELECT COUNT(*)
FROM cs_agent_message
WHERE created_at > '2026-03-09'
  AND context IS NULL;
-- 预期结果: 0

-- 2. 验证 context 字段包含 llm_params
SELECT COUNT(*)
FROM cs_agent_message
WHERE created_at > '2026-03-09'
  AND JSON_CONTAINS_PATH(context, 'one', '$.llm_params') = 0;
-- 预期结果: 0

-- 3. 验证 llm_params 包含必需字段
SELECT COUNT(*)
FROM cs_agent_message
WHERE created_at > '2026-03-09'
  AND (
    JSON_EXTRACT(context, '$.llm_params.stream') IS NULL
    OR JSON_EXTRACT(context, '$.llm_params.temperature') IS NULL
    OR JSON_EXTRACT(context, '$.llm_params.max_tokens') IS NULL
  );
-- 预期结果: 0

-- 4. 查看实际数据示例
SELECT
  id,
  message_id,
  context,
  created_at
FROM cs_agent_message
WHERE created_at > '2026-03-09'
LIMIT 5;
```

## 依赖和前置条件

### 依赖项

- **技术依赖**:
  - FastJSON（已引入，用于 JSON 序列化）
  - CsAgentProperties（已存在，用于获取配置）
  - Context 对象（已存在，用于获取 stream 参数）

- **团队依赖**: 无

- **环境依赖**: 无特殊要求

### 前置条件

- [ ] 方案评审通过
- [ ] 开发资源到位
- [ ] 测试环境就绪
- [ ] 数据库 context 字段已存在（已满足）

## 沟通计划

| 时间点 | 沟通对象 | 沟通内容 |
|--------|---------|---------|
| 重构前 | Tech Lead | 方案评审 |
| 代码实现完成 | 团队 | 代码审查 |
| 测试完成 | QA | 测试结果确认 |
| 部署前 | 运维 | 部署计划通知 |
| 重构完成 | 团队 | 成果分享（可选） |

## 参考资料

- **相关文档**:
  - `CsAgentMessage.java` - 实体类定义和使用规范（第 17-42 行）
  - `schema.sql` - 数据库表结构定义
  - `CLAUDE.md` - 项目开发规范

- **相关代码**:
  - `CsAgentRobotExecutor.publishConversationMessage()` - 当前实现（第 633-676 行）
  - `CsAgentProperties.LlmConfig` - LLM 配置类（第 110-146 行）
  - `Context.java` - 上下文对象定义

- **测试用例**:
  - `CsAgentMessageTest.testContextField()` - context 字段单元测试示例（第 86-116 行）

- **技术文章**:
  - MySQL JSON 数据类型文档: https://dev.mysql.com/doc/refman/8.0/en/json.html
  - FastJSON 使用指南: https://github.com/alibaba/fastjson/wiki
