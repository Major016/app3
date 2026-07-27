# AGENTS.md

> TextEngine (文本引擎系统) — AI 对话执行引擎，为文本/语音机器人提供 OpenAI 协议统一接口。
> 详细模块结构与核心流程见 [CLAUDE.md](./CLAUDE.md)，本文档专注 OpenCode Agent 易遗漏的关键信息。

---

## 构建 & 测试命令

**环境前提**：macOS + JDK 17，Maven 使用公司内部 profiles/settings/仓库。

```bash
# 设置 JDK 17
export JAVA_HOME=$(/usr/libexec/java_home -v 17)

# 完整构建（跳过测试）
mvn -P jdk17,arch-v2,sit -DskipTests=true \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  clean package

# 运行指定模块的全部测试
mvn test -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe

# 运行指定测试类（逗号分隔，支持通配符）
cd textengine-chat-graph
mvn test -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -Dtest=FlowCanvasJsonValidatorTest,EdgeRouterTest
```

**参数是必须的** — 缺少 profiles 或自定义 settings 会导致依赖解析失败。

---

## 测试规范

- **JUnit 4 必须** — 禁止使用 JUnit 5（`org.junit.Test`，不要 `org.junit.jupiter.api.Test`）
- **Mockito** 用于单元测试 mock
- 测试类命名：`*Test.java`（单元测试）、`*IntegrationTest.java`（集成测试）
- 当前各模块 `src/test/` 覆盖极低，`textengine-chat-graph` 仅覆盖最小闭环（19 个用例）

---

## 公司内部依赖

"公司内部依赖"即 `cn.caijiajia:*`，由父 POM `springboot-parent:1.0.0.RELEASE` 管理版本。

### BaseMapper 约定

`cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper<T>` 提供通用 CRUD。关键方法名映射：

| 操作 | BaseMapper 方法 |
|------|----------------|
| 新增 | `save(entity)`（**不是** `insert`） |
| 更新 | `update(entity)` |
| 条件查询 | `Condition<T>` API |

`FlowNodeInstanceMapper` 等 Mapper 继承 `BaseMapper` 后，调用方通过 `mapper.save(...)` 写入。

---

## 代码规范（强硬约束）

### Javadoc 注释 — 全量覆盖

**所有类、成员变量、方法必须添加符合 Javadoc 规范的注释。私有方法与公开方法同等要求，不允许缩写或省略。**

| 元素 | 要求 |
|------|------|
| **类** | 描述职责，可使用 `@author` / `@since` |
| **成员变量** | 说明用途，有特殊约束需注明 |
| **所有方法**（公开/私有） | 说明功能、`@param` 每个参数、`@return` 返回值、`@throws` 可能异常 |

> **禁止**：`/** 一句话。 */` 无 @param/@return 的简化写法。每个方法注解必须完整，包括简短的私有方法。getter/setter 可使用 `@param value 要设置的值` / `@return 当前值`。覆盖父类方法的子类方法如无新增逻辑可省略，否则仍需完整注解。

### 其他强制约定

- **UTF-8 编码**，单行 ≤ 120 字符
- **中文回复**默认（技术术语保留英文），代码命名全英文
- **禁止硬编码** — URL、状态码、常量走配置或枚举
- **禁止** `catch (Exception e)` — 必须捕获具体异常类型
- **注释解释"为什么"**，不是"是什么"
- **禁止在 Controller 直接操作数据库**
- **禁止 `any` 类型**（前端）/ **禁止业务逻辑写在枚举或工具类**（后端）
- **敏感信息禁止输出到日志**（密码、token、身份证号等）

### 常量集中管理

所有常量必须集中管理，禁止在业务类中定义 `private static final` 字符串/数字常量：

| 存放位置 | 用途 |
|---------|------|
| `textengine-chat-graph/.../common/constant/Constants.java` | 通用常量（ID 前缀、默认值、消息类型、表达式键名等） |
| `textengine-chat-graph/.../common/constant/RedisConstants.java` | Redis Key 前缀（格式统一 `te:*:*:`） |

- 新增常量时优先判断归属类，Redis 相关常量放入 `RedisConstants`，其余放入 `Constants`
- 如果常量在多个模块共享，放入 `textengine-common` 的对应常量类

---

## 模块速查

| 模块 | 用途 | 状态 |
|------|------|------|
| `textengine` | 主应用模块（OpenAI 接口、认证、流式响应） | 可运行 |
| `textengine-common` | 公共领域对象、枚举、DTO | 稳定 |
| `textengine-chat-graph` | 多轮对话流程引擎 | **部分实现** |
| `textengine-core` | 核心能力抽象 | 待完善 |
| `textengine-feignclient` | Feign 客户端 | 稳定 |
| `textengine-agent-cs` | 坐席模块 | 待完善 |
| `textengine-knowledge-rule` | 知识规则 | 待完善 |

---

## textengine-chat-graph 模块特别说明

### 实现状态

已实现最小闭环（编译 → 路由 → 节点执行 → 记录落库）：
- `START` / `REPLY` / `RETURN` 节点
- `DIRECT` / `DEFAULT` 边路由
- 节点生命周期（enter → doExecute → exit/fail）
- 消息持久化 & 节点实例记录

**以下节点仍为 TODO 桩代码**（`throw new UnsupportedOperationException("TODO")`）：
`FillSlotNodeExecutor`、`JudgementNodeExecutor`、`CallApiNodeExecutor`、`SubFlowNodeExecutor`、`TransferToHumanNodeExecutor`、`EscalateNodeExecutor`

**其他未实现**：`ConditionExpressionEvaluator`、`TemplateRenderer`、`VariablePathResolver`、`LlmServiceImpl`、`ApiServiceCaller`、管理端查询服务、灰度采样（`isHitGray` 默认返回 `false`）。

修改这些文件时需先实现逻辑，否则主循环推进到对应节点会抛异常。

### 技术栈

- **Aviator 5.4.3** — 表达式引擎
- **SnakeYAML** — YAML 解析
- **FastJSON 1.2.83** — JSON 序列化（**不是 Jackson**）
- MyBatis Mapper XML 路径：`src/main/resources/cn/caijiajia/textengine/chat/graph/mapper/`

---

## Git 规范

```
<type>(<scope>): <subject>
```
类型：`feat` / `fix` / `docs` / `style` / `refactor` / `perf` / `test` / `chore`

**禁止自动 commit** — 只有用户明确要求时才提交。

---

## 已知 Maven Warnings（不影响构建）

- `version contains an expression` — POM 中 `${project.release.version}` 写法
- `cobertura-maven-plugin version missing` — 已禁用（不兼容 JDK 17）
- `druid:1.2.11 POM invalid` — `systemPath` 非绝对路径（来自公司内部传递依赖）
