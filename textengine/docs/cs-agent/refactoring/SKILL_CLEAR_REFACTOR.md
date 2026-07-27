# SKILL 清除机制重构文档

## 变更概述

将 SKILL 清除功能从**信号机制**重构为**工具调用机制**，使 LLM 可以像调用 `i_set_skill_tool` 一样主动调用 `i_clear_skill_tool` 来清除当前激活的 SKILL。

## 变更日期

2026-03-09

## 变更原因

1. **统一交互方式**：原有的信号机制（在返回内容中加入 `###SKILL_COMPLETE###`）与工具调用机制不一致，增加了系统复杂度
2. **提升可控性**：工具调用机制更加明确和可控，LLM 可以在合适的时机主动清除 SKILL
3. **改善可维护性**：减少特殊信号处理逻辑，使代码更加清晰和易于维护

## 变更内容

### 1. 新增 `i_clear_skill_tool` 工具

**文件**: `SkillTools.java`

**位置**: 第 43-107 行

**功能**:
- 清除当前会话激活的所有 SKILL
- 从 Redis 清除会话状态
- 从当前上下文清除 SKILL
- 返回清除结果给 LLM

**工具定义**:
```java
@Tool(
    name = "i_clear_skill_tool",
    value = "清空当前已加载的Skill知识。当对话主题切换、问题已解决或需要重置上下文时使用。调用后active_skills将被清空。"
)
public String clearSkill()
```

**使用场景**:
- 用户问题已解决，不再需要当前 SKILL 的专业知识
- 用户切换到新的话题，需要清除旧的 SKILL
- 当前 SKILL 无法解决问题，需要回到基础能力

**返回格式**:
```json
{
  "success": true,
  "clearedSkills": "退款处理, 账户管理",
  "message": "已成功清除所有 SKILL（退款处理, 账户管理）。现在将使用基础能力回答用户问题。"
}
```

### 2. 移除信号机制相关代码

**文件**: `CsAgentRobotExecutor.java`

**移除内容**:

1. **常量定义** (第 68 行):
```java
private static final String SKILL_COMPLETE_SIGNAL = "###SKILL_COMPLETE###";
```

2. **信号检查方法** (第 502-530 行):
```java
private void checkAndClearSkill(AiMessage aiMessage, AgentContext context) {
    // 检查是否包含清除标记
    if (content != null && content.contains(SKILL_COMPLETE_SIGNAL)) {
        // 清除所有 SKILLS
        sessionStateManager.clearActiveSkills(context.getSessionId());
        context.setActiveSkills(new HashMap<>());
    }
}
```

3. **方法调用** (第 414 行):
```java
checkAndClearSkill(aiMessage, agentContext);
```

### 3. 更新 ToolsBuilder 工具构建逻辑

**文件**: `ToolsBuilder.java`

**变更内容**:

1. **SKILL 管理工具定义** (第 58-66 行):

**变更前**:
```java
/**
 * SKILL 管理工具
 * <p>用于加载和切换 SKILL</p>
 */
private static final String SKILL_MANAGEMENT_TOOL = "i_set_skill_tool";
```

**变更后**:
```java
/**
 * SKILL 管理工具
 * <p>用于加载、切换和清除 SKILL</p>
 */
private static final Set<String> SKILL_MANAGEMENT_TOOLS = Set.of(
        "i_set_skill_tool",
        "i_clear_skill_tool"
);
```

2. **构建始终可用的工具列表** (第 98-102 行):

**变更前**:
```java
private List<String> buildAlwaysAvailableTools() {
    List<String> alwaysAvailable = new ArrayList<>(CONTROL_FLOW_TOOLS);
    alwaysAvailable.add(SKILL_MANAGEMENT_TOOL);
    return alwaysAvailable;
}
```

**变更后**:
```java
private List<String> buildAlwaysAvailableTools() {
    List<String> alwaysAvailable = new ArrayList<>(CONTROL_FLOW_TOOLS);
    alwaysAvailable.addAll(SKILL_MANAGEMENT_TOOLS);
    return alwaysAvailable;
}
```

3. **更新类注释和日志说明**:
   - 将所有 "i_set_skill_tool" 的说明改为 "SKILL 管理工具"
   - 明确说明 `i_clear_skill_tool` 也是始终可用的工具

**影响**:
- `i_clear_skill_tool` 现在会被包含在每次构建的工具列表中
- 无论是否有激活的 SKILL，LLM 都可以调用 `i_clear_skill_tool`
- 与 `i_set_skill_tool` 保持一致的可用性

### 4. 更新注释说明

**文件**: `CsAgentRobotExecutor.java`

**位置**: 第 296-303 行

**变更前**:
```java
* <li>SKILL 清除：检测到 ###SKILL_COMPLETE### 标记时，自动清除当前 SKILL</li>
```

**变更后**:
```java
* <li>SKILL 清除：LLM 可以调用 i_clear_skill_tool 清除当前激活的 SKILL</li>
```

**位置**: 第 400-409 行

**变更前**:
```java
// 4.8 检查 SKILLS 是否变更，如果变更则更新 System Prompt
//     当调用 i_set_skill_tool 后，AgentContext 中的 activeSkills 会更新
```

**变更后**:
```java
// 4.8 检查 SKILLS 是否变更，如果变更则更新 System Prompt
//     当调用 i_set_skill_tool 或 i_clear_skill_tool 后，AgentContext 中的 activeSkills 会更新
```

## 影响范围

### 代码层面

1. **新增文件**: 无
2. **修改文件**:
   - `SkillTools.java`: 新增 `clearSkill()` 方法
   - `CsAgentRobotExecutor.java`: 移除信号机制相关代码
   - `ToolsBuilder.java`: 将 `i_clear_skill_tool` 加入始终可用的工具列表

### 功能层面

1. **向后兼容性**: ✅ 完全兼容
   - 原有的 `i_set_skill_tool` 功能不受影响
   - 新增的 `i_clear_skill_tool` 不影响现有功能

2. **LLM 行为变化**:
   - LLM 不再需要在回复中添加 `###SKILL_COMPLETE###` 信号
   - LLM 可以主动调用 `i_clear_skill_tool` 工具来清除 SKILL
   - 需要更新 System Prompt，告知 LLM 使用新的工具

### 配置层面

无需修改配置文件。

## 测试建议

### 单元测试

建议添加以下测试用例：

1. **正常清除测试**:
   - 激活 SKILL 后调用 `i_clear_skill_tool`
   - 验证 Redis 和上下文中的 SKILL 被清除

2. **空 SKILL 清除测试**:
   - 在没有激活 SKILL 的情况下调用 `i_clear_skill_tool`
   - 验证返回成功且不报错

3. **上下文缺失测试**:
   - 在 AgentContext 未设置的情况下调用
   - 验证返回错误信息

### 集成测试

1. **完整流程测试**:
   - 用户提问 → 激活 SKILL → 回答问题 → 清除 SKILL → 回到基础能力
   - 验证整个流程正常工作

2. **SKILL 切换测试**:
   - 激活 SKILL A → 清除 → 激活 SKILL B
   - 验证 SKILL 切换正常

## 迁移指南

### 对于开发者

1. **代码更新**:
   - 拉取最新代码
   - 重新编译项目

2. **System Prompt 更新**:
   - 移除关于 `###SKILL_COMPLETE###` 信号的说明
   - 添加 `i_clear_skill_tool` 工具的使用说明

### 对于 LLM Prompt

**移除**:
```
当你完成 SKILL 相关的任务后，在回复的开头添加 ###SKILL_COMPLETE### 标记来清除 SKILL。
```

**添加**:
```
当你完成 SKILL 相关的任务、用户切换话题或当前 SKILL 无法解决问题时，
可以调用 i_clear_skill_tool 工具来清除当前激活的 SKILL，回到基础能力。
```

## 回滚方案

如果需要回滚到信号机制：

1. 恢复 `CsAgentRobotExecutor.java` 中的以下内容：
   - `SKILL_COMPLETE_SIGNAL` 常量
   - `checkAndClearSkill()` 方法
   - 方法调用

2. 从 `SkillTools.java` 中移除 `clearSkill()` 方法

3. 恢复相关注释说明

## 相关文档

- [SKILL 管理机制设计](./SKILL_MANAGEMENT.md)
- [工具注册与调用机制](./TOOL_REGISTRY.md)
- [ReAct 循环实现](./REACT_LOOP.md)

## 变更记录

| 日期 | 版本 | 变更内容 | 作者 |
|------|------|---------|------|
| 2026-03-09 | 1.0 | 初始版本：将 SKILL 清除从信号机制改为工具调用机制 | zhangshixi + claude |
