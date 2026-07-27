# 阶段三（测试调试）Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 交付调试会话能力：创建会话、发送消息异步执行、长轮询获取执行日志、关闭会话；并补齐引擎关键路径测试与调试隔离机制。

**Architecture:** 在单一 Maven 模块 `textengine-flow` 内新增 `debug` 包承载调试 API 与 JSONL 日志机制，`engine` 包补充观测埋点；调试能力不侵入生产主链路。

**Tech Stack:** Java 17、Spring Boot 2.7、Reactor、MyBatis、Caffeine、JUnit4、Mockito、H2


---

## 模块与包名边界（阶段三）

- `textengine-flow`（单模块）
  - `cn.caijiajia.textengine.flow.debug.controller`
  - `cn.caijiajia.textengine.flow.debug.service`
  - `cn.caijiajia.textengine.flow.debug.session`
  - `cn.caijiajia.textengine.flow.debug.log`
  - `cn.caijiajia.textengine.flow.engine.observability`

物理边界：所有代码文件位于 `textengine-flow/src/main/java/...` 与 `textengine-flow/src/test/java/...`。

依赖方向（包级）：`flow.debug -> flow.engine`，`flow.debug -> flow.repository`，`flow.engine -> flow.repository`。

### Task 1: 新增调试模块与调试会话模型

**Files:**
- Modify: `pom.xml`
- Create: `textengine-flow/pom.xml`
- Create: `textengine-flow/src/main/java/.../session/DebugSession.java`
- Create: `textengine-flow/src/main/java/.../session/DebugSessionStore.java`
- Test: `textengine-flow/src/test/java/.../DebugSessionStoreTest.java`

- [ ] **Step 1: 写失败测试验证会话 TTL 过期**

```java
@Test
public void should_expire_session_after_timeout() {
    store.save(session);
    clock.fastForwardMinutes(31);
    assertNull(store.get(session.getSessionId()));
}
```

- [ ] **Step 2: 执行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=DebugSessionStoreTest test`
Expected: FAIL

- [ ] **Step 3: 实现调试模块 POM 与会话存储实现**

```java
Cache<String, DebugSession> sessionCache = Caffeine.newBuilder()
    .expireAfterWrite(Duration.ofMinutes(30))
    .maximumSize(10_000)
    .build();
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=DebugSessionStoreTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add pom.xml textengine-flow
git commit -m "feat(KFYW-0003): 新增flow调试模块与会话存储"
```

### Task 2: 实现四个调试 API

**Files:**
- Create: `textengine-flow/src/main/java/.../controller/FlowDebugController.java`
- Create: `textengine-flow/src/main/java/.../service/FlowDebugService.java`
- Create: `textengine-flow/src/main/java/.../dto/DebugCreateSessionReq.java`
- Create: `textengine-flow/src/main/java/.../dto/DebugChatReq.java`
- Test: `textengine-flow/src/test/java/.../FlowDebugControllerTest.java`

- [ ] **Step 1: 写失败测试覆盖4个端点**

```java
@Test
public void should_create_chat_logs_and_close_session() throws Exception {
    mockMvc.perform(post("/flow/manage/session/create")).andExpect(status().isOk());
    mockMvc.perform(post("/flow/manage/session/chat")).andExpect(status().isOk());
    mockMvc.perform(get("/flow/manage/session/logs")).andExpect(status().isOk());
    mockMvc.perform(post("/flow/manage/session/close")).andExpect(status().isOk());
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowDebugControllerTest test`
Expected: FAIL

- [ ] **Step 3: 实现控制器与服务接口**

```java
@PostMapping("/flow/manage/session/chat")
public ResultResp<Void> chat(@RequestBody @Valid DebugChatReq req) {
    flowDebugService.submitChat(req);
    return ResultResp.success();
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowDebugControllerTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0003): 完成调试会话四个API"
```

### Task 3: 实现异步执行与长轮询日志

**Files:**
- Create: `textengine-flow/src/main/java/.../log/DebugLogWriter.java`
- Create: `textengine-flow/src/main/java/.../log/DebugLogPollService.java`
- Modify: `textengine-flow/src/main/java/.../service/FlowDebugService.java`
- Test: `textengine-flow/src/test/java/.../DebugLogPollServiceTest.java`

- [ ] **Step 1: 写失败测试验证 afterIndex 增量返回**

```java
@Test
public void should_return_incremental_logs_by_after_index() {
    List<DebugLogRecord> logs = pollService.poll(sessionId, 10, 15_000);
    assertTrue(logs.stream().allMatch(log -> log.getIndex() > 10));
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=DebugLogPollServiceTest test`
Expected: FAIL

- [ ] **Step 3: 实现JSONL写入与长轮询阻塞逻辑**

```java
long deadline = System.currentTimeMillis() + timeoutMs;
while (System.currentTimeMillis() < deadline) {
    List<DebugLogRecord> delta = repository.queryAfter(sessionId, afterIndex);
    if (!delta.isEmpty()) {
        return delta;
    }
    LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(200));
}
return Collections.emptyList();
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=DebugLogPollServiceTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0003): 实现调试日志长轮询与增量拉取"
```

### Task 4: 引擎观测事件补齐（16类 DebugLogType）

**Files:**
- Create: `textengine-flow/src/main/java/.../observability/DebugLogType.java`
- Create: `textengine-flow/src/main/java/.../observability/DebugEventPublisher.java`
- Modify: `textengine-flow/src/main/java/.../core/FlowEngine.java`
- Test: `textengine-flow/src/test/java/.../DebugEventPublisherTest.java`

- [ ] **Step 1: 写失败测试校验节点跳转事件触发**

```java
@Test
public void should_publish_edge_jump_event() {
    flowEngine.run(context);
    verify(debugEventPublisher, atLeastOnce()).publish(argThat(e -> e.getType() == DebugLogType.EDGE_JUMP));
}
```

- [ ] **Step 2: 执行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=DebugEventPublisherTest test`
Expected: FAIL

- [ ] **Step 3: 增加事件发布埋点**

```java
debugEventPublisher.publish(DebugEvent.edgeJump(
    context.getSessionId(), currentNodeCode, nextNodeCode, edgeType));
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=DebugEventPublisherTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0003): 补齐flow引擎调试事件埋点"
```

### Task 5: 调试与生产隔离保证

**Files:**
- Modify: `textengine/src/main/java/cn/caijiajia/textengine/config/Configs.java`
- Create: `textengine-flow/src/main/java/.../config/FlowDebugSwitchConfig.java`
- Test: `textengine-flow/src/test/java/.../FlowDebugSwitchConfigTest.java`

- [ ] **Step 1: 写失败测试验证生产关闭调试API**

```java
@Test
public void should_disable_debug_api_when_switch_off() {
    assertFalse(context.containsBean("flowDebugController"));
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowDebugSwitchConfigTest test`
Expected: FAIL

- [ ] **Step 3: 实现开关控制装配**

```java
@ConditionalOnProperty(prefix = "textengine.flow.debug", name = "enabled", havingValue = "true")
@Configuration
public class FlowDebugSwitchConfig {
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=FlowDebugSwitchConfigTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow textengine/src/main/java
git commit -m "feat(KFYW-0003): 增加调试能力环境隔离开关"
```

### Task 6: 阶段三验收与运行文档

**Files:**
- Create: `docs/cs-flow/plan/phase-3-acceptance-checklist.md`
- Modify: `docs/cs-flow/design/api/debug-api-design.md`

- [ ] **Step 1: 编写验收项清单**

```markdown
- [ ] create/chat/logs/close 四接口联调通过
- [ ] logs支持afterIndex增量拉取
- [ ] 调试事件类型覆盖16类
- [ ] 生产环境可关闭调试接口
```

- [ ] **Step 2: 运行阶段三回归**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -am test`
Expected: PASS

- [ ] **Step 3: 更新调试API设计文档字段约束**

```markdown
补充sessionId、afterIndex、timeoutMs的边界与默认值，避免前后端歧义。
```

- [ ] **Step 4: Commit**

```bash
git add docs/cs-flow/plan/phase-3-acceptance-checklist.md docs/cs-flow/design/api/debug-api-design.md
git commit -m "docs(KFYW-0003): 完成阶段三测试调试验收文档"
```
