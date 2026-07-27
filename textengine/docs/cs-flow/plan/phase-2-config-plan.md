# 阶段二（配置端完善）Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 完整交付流程管理配置端能力：版本状态机、启停规则、场景管理、YAML结构校验、主子流程管理与发布前置约束。

**Architecture:** 在单一 Maven 模块 `textengine-flow` 内扩展配置治理子域，`config` 包负责流程状态流转事务与 API 管理，`repository` 包负责版本/场景/变更日志持久化，`engine` 侧保持稳定。

**Tech Stack:** Java 17、Spring Boot 2.7、MyBatis、Hibernate Validator、JUnit4、Mockito、H2


---

## 模块与包名边界（阶段二）

- `textengine-flow`（单模块）
  - `cn.caijiajia.textengine.flow.config.controller.manage`
  - `cn.caijiajia.textengine.flow.config.service.version`
  - `cn.caijiajia.textengine.flow.config.service.scenario`
  - `cn.caijiajia.textengine.flow.config.validator`
  - `cn.caijiajia.textengine.flow.repository.repo.config`
  - `cn.caijiajia.textengine.flow.repository.mapper`
  - `cn.caijiajia.textengine.flow.repository.entity`

物理边界：所有代码文件位于 `textengine-flow/src/main/java/...` 与 `textengine-flow/src/test/java/...`。

依赖方向（包级）：`flow.config -> flow.repository`，`flow.engine -> flow.repository`。

### Task 1: 扩展配置域数据模型（版本/场景/变更日志）

**Files:**
- Create: `textengine-flow/src/main/java/.../entity/FlowScenario.java`
- Create: `textengine-flow/src/main/java/.../entity/FlowVersionLog.java`
- Create: `textengine-flow/src/main/java/.../entity/FlowSamplingConfig.java`
- Create: `textengine-flow/src/main/java/.../repo/FlowVersionRepository.java`
- Test: `textengine-flow/src/test/java/.../FlowVersionRepositoryTest.java`

- [ ] **Step 1: 写失败测试验证版本状态查询**

```java
@Test
public void should_find_latest_draft_version() {
    FlowVersion draft = flowVersionRepository.findLatestDraft("repaymentFlow");
    assertEquals("DRAFT", draft.getVersionStatus());
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowVersionRepositoryTest test`
Expected: FAIL

- [ ] **Step 3: 实现实体、Mapper、Repository 查询能力**

```java
public FlowVersion findLatestDraft(String flowCode) {
    return flowVersionMapper.selectLatestByStatus(flowCode, "DRAFT");
}
```

- [ ] **Step 4: 测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowVersionRepositoryTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0002): 扩展流程配置域仓储模型"
```

### Task 2: 实现版本状态机服务

**Files:**
- Create: `textengine-flow/src/main/java/.../service/version/FlowVersionStateMachineService.java`
- Create: `textengine-flow/src/main/java/.../enums/FlowVersionStatus.java`
- Test: `textengine-flow/src/test/java/.../FlowVersionStateMachineServiceTest.java`

- [ ] **Step 1: 写失败测试覆盖合法与非法状态流转**

```java
@Test
public void should_reject_transition_from_published_to_draft() {
    assertThrows(OpenAiBizException.class,
        () -> stateMachine.checkTransition("PUBLISHED", "DRAFT"));
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowVersionStateMachineServiceTest test`
Expected: FAIL

- [ ] **Step 3: 实现状态机矩阵校验**

```java
private static final Map<String, Set<String>> ALLOWED = Map.of(
    "DRAFT", Set.of("DRY_RUN", "PUBLISHED"),
    "DRY_RUN", Set.of("DRY_RUN_DONE", "DRAFT"),
    "DRY_RUN_DONE", Set.of("GRAY", "DRAFT"),
    "GRAY", Set.of("PUBLISHED", "DRAFT"),
    "PUBLISHED", Set.of("DEPRECATED"),
    "DEPRECATED", Set.of()
);
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowVersionStateMachineServiceTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0002): 实现流程版本状态机服务"
```

### Task 3: 流程启停与主子流程约束

**Files:**
- Create: `textengine-flow/src/main/java/.../service/FlowLifecycleService.java`
- Modify: `textengine-flow/src/main/java/.../controller/FlowController.java`
- Test: `textengine-flow/src/test/java/.../FlowLifecycleServiceTest.java`

- [ ] **Step 1: 写失败测试覆盖子流程被引用不可停用**

```java
@Test
public void should_forbid_stop_sub_flow_when_referenced_by_enabled_main_flow() {
    assertThrows(OpenAiBizException.class,
        () -> flowLifecycleService.stopFlow("subRefundFlow", "tester"));
}
```

- [ ] **Step 2: 执行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowLifecycleServiceTest test`
Expected: FAIL

- [ ] **Step 3: 实现启停规则与冻结校验**

```java
if (isSubFlow(flowCode) && hasEnabledMainFlowReference(flowCode)) {
    throw ExpUtil.biz(OpenAiErrorEnum.INSUFFICIENT_PERMISSIONS, "子流程被启用主流程引用，禁止停用");
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowLifecycleServiceTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0002): 完成流程启停与主子流程约束"
```

### Task 4: YAML 保存双重校验（语法+结构）

**Files:**
- Modify: `textengine-flow/src/main/java/.../validator/FlowYamlValidator.java`
- Create: `textengine-flow/src/main/java/.../validator/FlowSemanticValidator.java`
- Test: `textengine-flow/src/test/java/.../FlowYamlValidatorTest.java`

- [ ] **Step 1: 写失败测试，要求一次返回全部错误**

```java
@Test
public void should_collect_all_yaml_errors() {
    ValidationResult result = validator.validate(invalidYaml);
    assertTrue(result.getErrors().size() >= 2);
}
```

- [ ] **Step 2: 执行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowYamlValidatorTest test`
Expected: FAIL

- [ ] **Step 3: 实现双层校验并聚合错误**

```java
public ValidationResult validate(String yamlContent) {
    List<String> errors = new ArrayList<>();
    errors.addAll(syntaxValidator.validate(yamlContent));
    errors.addAll(semanticValidator.validate(yamlContent));
    return ValidationResult.of(errors);
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowYamlValidatorTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0002): 增加yaml语法与结构双重校验"
```

### Task 5: 场景管理与默认场景唯一性约束

**Files:**
- Create: `textengine-flow/src/main/java/.../controller/FlowScenarioController.java`
- Create: `textengine-flow/src/main/java/.../service/scenario/FlowScenarioService.java`
- Test: `textengine-flow/src/test/java/.../FlowScenarioServiceTest.java`

- [ ] **Step 1: 写失败测试覆盖 default 场景唯一**

```java
@Test
public void should_reject_second_default_scenario() {
    assertThrows(OpenAiBizException.class,
        () -> flowScenarioService.saveScenario(reqWithDefaultTrue));
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowScenarioServiceTest test`
Expected: FAIL

- [ ] **Step 3: 实现场景增删改查与唯一性校验**

```java
if (request.getDefaultScenario() && repository.existsDefault(flowCode, null)) {
    throw ExpUtil.biz(OpenAiErrorEnum.INVALID_API_KEY, "default场景最多一个");
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowScenarioServiceTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0002): 新增流程场景管理能力"
```

### Task 6: 阶段二验收与回归

**Files:**
- Create: `docs/cs-flow/plan/phase-2-acceptance-checklist.md`
- Modify: `docs/cs-flow/design/engine/设计_状态图.md`

- [ ] **Step 1: 编写验收项清单**

```markdown
- [ ] 版本状态流转符合矩阵约束
- [ ] 启停规则可阻断非法操作
- [ ] YAML校验一次返回全部错误
- [ ] 场景default唯一性生效
```

- [ ] **Step 2: 执行阶段二回归测试**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -am test`
Expected: PASS

- [ ] **Step 3: 更新状态图文档中的配置态补充说明**

```markdown
补充配置端状态约束与非法流转错误码映射，确保实现与设计一致。
```

- [ ] **Step 4: Commit**

```bash
git add docs/cs-flow/plan/phase-2-acceptance-checklist.md docs/cs-flow/design/engine/设计_状态图.md
git commit -m "docs(KFYW-0002): 补充阶段二配置能力验收清单"
```
