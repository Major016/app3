# Prompt 片段集中管理方案设计

> 状态: 待实施 | 日期: 2026-03-11

## 背景

textengine-agent-cs 模块中，动态修改系统提示词的注入文本散落在多个类中，不便于统一管理和维护。
本文档记录分析结果和重构方案，供后续实施参考。

## 目标

在 `cn.caijiajia.textengine.agent.cs.agent.prompt` 包中新建 `PromptFragments` 常量类，
将所有动态注入到 System Prompt 或作为工具反馈返回给 LLM 的文本片段集中管理。

## 现状分析：注入文本分布

### 分类

| 类别 | 说明 | 是否提取 |
|------|------|---------|
| System Prompt 片段 | 直接拼接进 System Prompt 的 Markdown 片段 | **是** |
| 用户回复话术 | 不经过 LLM，直接返回给用户的固定话术 | 否 |
| 工具反馈文本 | 工具执行结果，作为 ToolMessage 返回给 LLM | **是** |
| @Tool 注解描述 | 工具描述，LLM 可见 | 否 |

### 详细清单

#### 1. System Prompt 片段

| 来源文件 | 位置 | 内容 |
|---------|------|------|
| `PromptBuilder` | `appendUserLoginStatus()` | `## 当前用户状态` + `**登录状态**: 已登录/未登录` |
| `PromptBuilder` | `appendSkillsMetadata()` | `## 可用 Skills 列表 (skill_meta_list)` |
| `PromptBuilder` | `appendSkillsMetadata()` | Skills metadata 格式模板（`### %s` / `- **描述**: %s` / `- **分类**: %s` / `- **工具**: %s` / `- **References**:` / `` `%s`: %s ``) |
| `PromptBuilder` | `appendCurrentSkills()` | `## 当前专业领域知识 (Active Skills)` + 引导语 |
| `PromptBuilder` | `appendCurrentSkills()` | `#### 参考资料 (References)` + Reference 格式模板 |
| `PromptBuilder` | `appendCurrentSkills()` | Skills 分隔符 `---` |
| `CsAgentRobotExecutor` | `forceAnswerInSystemPrompt()` | `## 重要提示` + 强制回答指令 |

#### 2. 工具反馈文本

| 来源文件 | 位置 | 内容 |
|---------|------|------|
| `SkillTools` | `clearSkill()` | `已成功清除所有 SKILL（%s）。现在将使用基础能力回答用户问题。` |
| `SkillTools` | `useSkill()` | `成功激活 %d 个 SKILL。这些 SKILL 的内容已注入到系统提示词中...` |
| `SkillTools` | `useSkill()` | `所有 SKILL 加载失败，请检查 SKILL 名称是否正确` |
| `ToolExecutor` | `executeTools()` | `工具执行失败: %s。错误信息: %s` |

#### 3. 用户回复话术（不提取）

| 来源文件 | 位置 | 内容 |
|---------|------|------|
| `CsAgentRobotExecutor` | `buildConcurrentErrorResult()` | `您的上一条消息正在处理中，请稍后再试` |
| `CsAgentRobotExecutor` | `executeReActLoop()` | `抱歉，我暂时无法回答您的问题。` |
| `CsAgentRobotExecutor` | `buildResponseMessage()` | 各退出类型对应的回复话术（升级/转人工/超范围/完成） |

## 重构方案

### 文件结构

```
agent/prompt/
├── PromptBuilder.java      # 已有 - 组装逻辑
├── PromptLoader.java        # 已有 - 加载 .md 文件
└── PromptFragments.java     # 新建 - 所有注入文本常量
```

### PromptFragments 常量分区

```java
public final class PromptFragments {
    private PromptFragments() {}

    // ============ System Prompt 片段 ============

    // -------- 用户状态 section --------
    SECTION_USER_STATUS            // "\n\n## 当前用户状态\n\n"
    USER_LOGIN_STATUS_FORMAT       // "**登录状态**: %s\n"
    LOGIN_STATUS_LOGGED_IN         // "已登录"
    LOGIN_STATUS_NOT_LOGGED_IN     // "未登录"

    // -------- Skills Metadata section --------
    SECTION_SKILLS_META            // "\n\n## 可用 Skills 列表 (skill_meta_list)\n\n"
    SKILL_META_NAME_FORMAT         // "### %s\n"
    SKILL_META_DESC_FORMAT         // "- **描述**: %s\n"
    SKILL_META_CATEGORY_FORMAT     // "- **分类**: %s\n"
    SKILL_META_TOOLS_FORMAT        // "- **工具**: %s\n"
    SKILL_META_REFERENCES_HEADER   // "- **References**:\n"
    SKILL_META_REFERENCE_FORMAT    // "  - `%s`: %s\n"

    // -------- Active Skills section --------
    SECTION_ACTIVE_SKILLS          // "\n\n## 当前专业领域知识 (Active Skills)\n\n"
    ACTIVE_SKILLS_GUIDE            // "以下是当前激活的专业领域知识..."
    ACTIVE_SKILL_TITLE_FORMAT      // "### %d. %s\n\n"
    ACTIVE_SKILL_REFERENCES_HEADER // "#### 参考资料 (References)\n\n"
    ACTIVE_SKILL_REF_TITLE_FORMAT  // "**%d. %s**\n\n"
    ACTIVE_SKILL_REF_DEFAULT_NAME  // "Reference"
    ACTIVE_SKILL_REF_DESC_FORMAT   // "*描述*: %s\n\n"
    SKILL_SEPARATOR                // "---\n\n"

    // -------- 强制回答指令 --------
    FORCE_ANSWER_INSTRUCTION       // "\n\n## 重要提示\n\n这是本轮你的最后一次机会..."

    // ============ 工具反馈文本 ============
    SKILL_CLEAR_SUCCESS_FORMAT     // "已成功清除所有 SKILL（%s）..."
    SKILL_SET_SUCCESS_FORMAT       // "成功激活 %d 个 SKILL..."
    SKILL_SET_ALL_FAILED           // "所有 SKILL 加载失败..."
    TOOL_EXEC_ERROR_FORMAT         // "工具执行失败: %s。错误信息: %s"
}
```

### 涉及修改的文件（4个）

| 文件 | 修改内容 |
|------|---------|
| `PromptBuilder.java` | 所有硬编码片段替换为 `PromptFragments.*` 常量 |
| `CsAgentRobotExecutor.java` | `forceAnswerInSystemPrompt()` 中的强制回答指令替换 |
| `SkillTools.java` | `clearSkill()` / `useSkill()` 中的反馈文本替换 |
| `ToolExecutor.java` | `executeTools()` 中的错误反馈文本替换 |

### System Prompt 完整组装流程

```
[1] Base Prompt (l1_system.md / l2_system.md)
      ← PromptLoader 启动时加载并缓存

[2] Skills Metadata ("## 可用 Skills 列表")
      ← PromptBuilder.appendSkillsMetadata()
      ← 数据来源: SkillManager → 知识库服务

[3] Active Skill Content ("## 当前专业领域知识")
      ← PromptBuilder.appendCurrentSkills()
      ← 仅当有 SKILL 被 i_set_skill_tool 激活时

[4] User Login Status ("## 当前用户状态")
      ← PromptBuilder.appendUserLoginStatus()
      ← 放在末尾以提高 LLM prefix cache 命中率

[5] Force Answer (条件追加，仅最后一次 ReAct 循环)
      ← CsAgentRobotExecutor.forceAnswerInSystemPrompt()
```

动态更新触发点：
- `i_set_skill_tool` / `i_clear_skill_tool` 调用后，`CsAgentRobotExecutor.updateSystemPrompt()` 检测变更并重建 System Prompt