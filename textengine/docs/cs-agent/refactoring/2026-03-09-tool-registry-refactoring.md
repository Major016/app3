# ToolRegistry 重构总结

**日期**: 2026-03-09
**作者**: zhangshixi + claude

## 一、重构目标

1. **简化 ToolRegistry**：将工具执行逻辑提取到独立的 Caller 类
2. **支持上下文参数注入**：从 AgentContext 自动注入 UID 参数
3. **统一命名规范**：使用更清晰的类名和枚举值

## 二、核心修改

### 2.1 新增文件

#### AnnoToolCaller.java
- **位置**: `cn.caijiajia.textengine.agent.cs.tool.AnnoToolCaller`
- **职责**: 执行通过 @Tool 注解声明的工具方法
- **核心方法**:
  ```java
  public String execute(String toolName, Object toolProvider,
                        Method method, ToolExecutionRequest request)
  ```
- **执行流程**:
  1. 解析 LLM 返回的 JSON 参数
  2. 根据方法签名进行类型转换
  3. 通过反射调用工具方法
  4. 返回执行结果

#### ConfigToolCaller.java
- **位置**: `cn.caijiajia.textengine.agent.cs.tool.ConfigToolCaller`
- **职责**: 执行通过 YAML 声明式配置的 API 工具
- **核心方法**:
  ```java
  public String execute(String toolName, ApiToolProperties.ToolDef toolDef,
                        ApiToolProperties.Defaults defaults, ToolExecutionRequest request)
  ```
- **执行流程**:
  1. 解析 LLM 参数
  2. **注入上下文参数**（从 AgentContext 提取 UID）
  3. 合并固定参数
  4. 处理路径参数
  5. 发起 HTTP 请求
  6. 返回响应结果

### 2.2 修改文件

#### ToolRegistry.java
**变更内容**:
1. **依赖注入**: 注入 `AnnoToolCaller` 和 `ConfigToolCaller`
   ```java
   @RequiredArgsConstructor
   public class ToolRegistry {
       private final AnnoToolCaller annoToolCaller;
       private final ConfigToolCaller configToolCaller;
   ```

2. **枚举重命名**:
   - `ToolType.ANNOTATED` → `ToolType.ANNOTATION`
   - `ToolType.API` → `ToolType.CONFIGURATION`

3. **执行委托**:
   ```java
   public String executeTool(ToolExecutionRequest request) {
       return switch (entry.toolType) {
           case ANNOTATION -> annoToolCaller.execute(...);
           case CONFIGURATION -> configToolCaller.execute(...);
       };
   }
   ```

4. **代码精简**: 从 ~750 行减少到 ~470 行（减少 ~280 行）

#### CsAgentProperties.java
**新增字段**:
```java
public static class ToolDef {
    /**
     * 上下文参数映射，从 AgentContext 中提取 UID 并注入到请求中
     * 格式：Map<参数名, "uid">
     * 示例：{"uid": "uid"} 表示将 AgentContext.userId 注入为参数 uid
     */
    private Map<String, String> contextParams;
}
```

#### application.properties
**修改内容**: 所有 12 个 API 工具配置添加上下文参数注入

**修改前**:
```json
{
  "name": "r_query_order_list",
  "parameters": [
    {"name": "uid", "type": "string", "required": true, "description": "用户ID"}
  ]
}
```

**修改后**:
```json
{
  "name": "r_query_order_list",
  "contextParams": {"uid": "uid"},
  "parameters": [
    // uid 参数已移除，由系统自动注入
  ]
}
```

**影响的工具**:
1. r_query_order_list
2. r_query_user_tags
3. r_query_rights_usage
4. r_check_refund_eligibility
5. submit_refund
6. w_submit_refund_with_class1_whitelist
7. w_submit_refund_with_super_whitelist
8. w_close_membership
9. w_create_agreement_ticket
10. w_create_refund_diff_ticket
11. w_create_supplier_callback_ticket
12. w_create_invoice_ticket

### 2.3 测试文件

#### ToolRegistryTest.java
**修改内容**:
1. 添加 Caller 依赖字段
2. 在 setUp() 中创建真实的 Caller 实例并注入
3. 更新类注释说明使用真实实例

**修改前**:
```java
@BeforeEach
public void setUp() {
    toolRegistry = new ToolRegistry();
    toolRegistry.init();
}
```

**修改后**:
```java
private AnnoToolCaller annoToolCaller;
private ConfigToolCaller configToolCaller;

@BeforeEach
public void setUp() {
    annoToolCaller = new AnnoToolCaller();
    configToolCaller = new ConfigToolCaller();
    toolRegistry = new ToolRegistry(annoToolCaller, configToolCaller);
    toolRegistry.init();
}
```

**测试结果**: ✅ 所有 14 个测试用例通过

## 三、上下文参数注入机制

### 3.1 配置方式
```json
{
  "contextParams": {
    "uid": "uid"
  }
}
```
- **Key**: API 参数名（发送给后端的参数名）
- **Value**: 上下文字段名（目前仅支持 "uid"）

### 3.2 执行流程
```
LLM 输出参数
    ↓
ConfigToolCaller.execute()
    ↓
1. 解析 LLM 参数 → params
    ↓
2. extractContextParams() → 从 AgentContext 提取 userId
    ↓
3. params.putAll(contextParams) → 注入 UID
    ↓
4. params.putAll(fixedParams) → 合并固定参数
    ↓
5. 发起 HTTP 请求
```

### 3.3 参数优先级
1. **LLM 参数** - LLM 输出的参数（最低优先级）
2. **上下文参数** - 从 AgentContext 注入的 UID
3. **固定参数** - YAML 配置的 fixedParams（最高优先级）

### 3.4 错误处理
- AgentContext 未设置 → 记录 WARN 日志，返回空 Map
- userId 为空 → 记录 WARN 日志，返回空 Map
- 不支持的上下文字段 → 记录 WARN 日志，跳过该字段

## 四、多 SKILL 架构确认

### 4.1 数据结构
```java
// AgentContext.java
private Map<String, List<String>> activeSkills;

// SessionState.java
private Map<String, List<String>> activeSkills;
```

### 4.2 核心组件支持情况

| 组件 | 支持状态 | 说明 |
|------|---------|------|
| SkillTools.useSkill() | ✅ 已支持 | 接收 `Map<String, List<String>>` |
| SessionStateManager | ✅ 已支持 | 存储/读取多个 SKILLS（JSON 序列化） |
| PromptBuilder | ✅ 已支持 | 遍历所有 SKILLS 并注入内容 |
| ToolsBuilder | ✅ 已支持 | 合并所有 SKILLS 的工具列表 |

### 4.3 执行流程
```
LLM 输出: {"skill1": ["ref1", "ref2"], "skill2": ["ref3"]}
    ↓
SkillTools.useSkill()
    ↓
遍历每个 SKILL:
  - 调用 SkillManager.getSkillDetail()
  - 收集成功加载的 SKILLS
    ↓
保存到 Redis (替换模式)
    ↓
设置到 AgentContext
    ↓
下一轮对话:
  - PromptBuilder 注入所有 SKILL 内容
  - ToolsBuilder 构建所有 SKILL 的工具
```

## 五、命名规范

### 5.1 类名变更
| 原名称 | 新名称 | 说明 |
|--------|--------|------|
| AnnotatedToolExecutor | AnnoToolCaller | 注解工具调用器 |
| ConfigurableToolExecutor | ConfigToolCaller | 配置工具调用器 |

### 5.2 枚举值变更
| 原名称 | 新名称 | 说明 |
|--------|--------|------|
| ToolType.ANNOTATED | ToolType.ANNOTATION | 注解工具 |
| ToolType.API | ToolType.CONFIGURATION | 动态配置工具 |

### 5.3 注释更新
- 类注释：更新为新的类名和枚举值
- 方法注释：统一使用"动态配置工具"替代"Api 工具"
- 字段注释：更新为"动态配置工具字段"

## 六、代码质量指标

### 6.1 代码行数变化
| 文件 | 修改前 | 修改后 | 变化 |
|------|--------|--------|------|
| ToolRegistry.java | ~750 行 | ~470 行 | -280 行 (-37%) |
| AnnoToolCaller.java | 0 行 | ~148 行 | +148 行 |
| ConfigToolCaller.java | 0 行 | ~192 行 | +192 行 |
| **总计** | ~750 行 | ~810 行 | +60 行 (+8%) |

### 6.2 职责分离
- **ToolRegistry**: 专注于工具注册和管理
- **AnnoToolCaller**: 专注于注解工具执行
- **ConfigToolCaller**: 专注于配置工具执行和上下文注入

### 6.3 测试覆盖
- ✅ ToolRegistryTest: 14/14 测试通过
- ✅ 编译成功，无警告

## 七、影响范围

### 7.1 向后兼容性
- ✅ 所有现有功能保持不变
- ✅ API 接口无变化
- ✅ 配置格式向后兼容（新增 contextParams 字段）

### 7.2 依赖变化
- ToolRegistry 新增依赖：AnnoToolCaller、ConfigToolCaller
- 其他组件无变化

### 7.3 配置变化
- application.properties: 所有 API 工具添加 contextParams
- 移除 uid 参数的 LLM 输出要求

## 八、后续优化建议

### 8.1 扩展上下文参数支持
当前仅支持 UID，未来可扩展：
- sessionId
- messageId
- level
- 其他业务上下文字段

### 8.2 增强错误处理
- 上下文参数缺失时的降级策略
- 参数注入失败的重试机制

### 8.3 性能优化
- 缓存 AgentContext 避免重复获取
- 批量注入多个上下文参数

### 8.4 监控和日志
- 添加上下文参数注入的 Metrics
- 记录参数注入的详细日志（DEBUG 级别）

## 九、验证清单

- [x] 代码编译通过
- [x] 单元测试通过（14/14）
- [x] 注释更新完整
- [x] 命名规范统一
- [x] 向后兼容性验证
- [x] 文档更新完整

## 十、参考文档

- [API 工具上下文参数注入示例](../references/api-tool-context-params-example.md)
- [ToolRegistry 架构设计](../architecture.md#工具注册中心)
- [SKILL 机制说明](../architecture.md#skill-机制)
