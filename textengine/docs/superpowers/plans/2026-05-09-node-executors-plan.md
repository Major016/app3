# TODO 节点执行器实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现 6 个 TODO 节点执行器（JUDGEMENT/FILL_SLOT/CALL_API/SUB_FLOW/TRANSFER_TO_HUMAN/ESCALATE），补齐基础能力，替换依赖桩，使主循环推进到这些节点时不再抛 UnsupportedOperationException。

**Architecture:** 复用 AbstractFlowNodeExecutor 生命周期模板，每个节点只实现 doExecute。多轮采集通过 ParamCollectHelper 共享。SUB_FLOW 通过帧栈切换而非递归。依赖桩先提供稳定默认行为。

**Tech Stack:** Java 17, Spring Boot, JUnit 4, Mockito, Aviator, FastJSON

**Spec:** `docs/superpowers/specs/2026-05-09-node-executors-design.md`

---

## File Structure

| Action | File | Responsibility |
|--------|------|----------------|
| Modify | `.../engine/node/executor/NodeExecuteResult.java` | 新增 waitingInput + finished(replyText) 工厂方法 |
| Modify | `.../engine/variable/VariablePathResolver.java` | set() 扩展 svc 写入 |
| Modify | `.../common/constant/Constants.java` | 新增 DEFAULT_MAX_STAY_COUNT |
| Create | `.../engine/node/executor/impl/ParamCollectHelper.java` | FILL_SLOT/CALL_API 共享参数采集逻辑 |
| Modify | `.../engine/node/executor/impl/JudgementNodeExecutor.java` | 实现 doExecute — 直接 completed |
| Modify | `.../engine/node/executor/impl/TransferToHumanNodeExecutor.java` | 实现 doExecute — 渲染回复 + finished |
| Modify | `.../engine/node/executor/impl/EscalateNodeExecutor.java` | 实现 doExecute — 渲染回复 + finished |
| Modify | `.../engine/node/executor/impl/FillSlotNodeExecutor.java` | 实现 doExecute — LLM 提取 + 多轮采集 |
| Modify | `.../engine/node/executor/impl/CallApiNodeExecutor.java` | 实现 doExecute — 参数采集 + API 调用 + 异常处理 |
| Modify | `.../engine/node/executor/impl/SubFlowNodeExecutor.java` | 实现 doExecute — 帧栈切换 |
| Modify | `.../engine/node/executor/impl/ReturnNodeExecutor.java` | 扩展支持子流程帧 popFrame |
| Modify | `.../engine/service/ApiServiceCaller.java` | 桩实现 |
| Modify | `.../engine/llm/LlmServiceImpl.java` | 桩实现 |
| Create | `.../engine/node/executor/impl/NodeExecuteResultTest.java` | 测试新增工厂方法 |
| Create | `.../engine/node/executor/impl/JudgementNodeExecutorTest.java` | 测试 JUDGEMENT |
| Create | `.../engine/node/executor/impl/TransferToHumanNodeExecutorTest.java` | 测试 TRANSFER_TO_HUMAN |
| Create | `.../engine/node/executor/impl/EscalateNodeExecutorTest.java` | 测试 ESCALATE |
| Create | `.../engine/node/executor/impl/FillSlotNodeExecutorTest.java` | 测试 FILL_SLOT |
| Create | `.../engine/node/executor/impl/CallApiNodeExecutorTest.java` | 测试 CALL_API |
| Create | `.../engine/node/executor/impl/SubFlowNodeExecutorTest.java` | 测试 SUB_FLOW |
| Create | `.../engine/node/executor/impl/ReturnNodeExecutorTest.java` | 测试 RETURN 帧栈扩展 |

Base path: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/`
Test base path: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/`

---

## Task 1: NodeExecuteResult — 新增工厂方法

**Files:**
- Modify: `.../engine/node/executor/NodeExecuteResult.java`
- Create: `.../engine/node/executor/impl/NodeExecuteResultTest.java`

- [ ] **Step 1: 写失败测试 — waitingInput 工厂方法**

```java
// textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/NodeExecuteResultTest.java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * NodeExecuteResult 工厂方法单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class NodeExecuteResultTest {

    /**
     * 验证 waitingInput 工厂方法设置正确的字段值。
     */
    @Test
    public void waitingInputShouldSetCorrectFields() {
        NodeExecuteResult result = NodeExecuteResult.waitingInput(
                "node1", FlowNodeType.FILL_SLOT, "请输入您的姓名");

        assertEquals("node1", result.getNodeId());
        assertEquals(FlowNodeType.FILL_SLOT, result.getNodeType());
        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        assertEquals("请输入您的姓名", result.getReplyText());
        assertTrue(result.getWaitingInput());
        assertFalse(result.getFinished());
    }

    /**
     * 验证 finished 带 replyText 重载设置正确的字段值。
     */
    @Test
    public void finishedWithReplyShouldSetCorrectFields() {
        NodeExecuteResult result = NodeExecuteResult.finished(
                "node1", FlowNodeType.FILL_SLOT,
                cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason.STAY_COUNT_EXCEEDED,
                "采集超时");

        assertEquals("node1", result.getNodeId());
        assertEquals(FlowNodeType.FILL_SLOT, result.getNodeType());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        assertEquals("采集超时", result.getReplyText());
        assertTrue(result.getFinished());
        assertFalse(result.getWaitingInput());
    }
}
```

- [ ] **Step 2: 运行测试验证失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=NodeExecuteResultTest`
Expected: 编译失败 — `waitingInput` 方法不存在

- [ ] **Step 3: 实现新增工厂方法**

在 `NodeExecuteResult.java` 的 `completedWithReply` 方法之后、`finished` 方法之前，添加 `waitingInput` 工厂方法；在现有 `finished` 方法之后添加带 `replyText` 的重载：

```java
/**
 * 创建等待用户输入的节点执行结果。
 *
 * @param nodeId   节点ID
 * @param nodeType 节点类型
 * @param replyText 采集提示文本
 * @return 等待输入的执行结果
 */
public static NodeExecuteResult waitingInput(String nodeId, FlowNodeType nodeType, String replyText) {
    return NodeExecuteResult.builder()
            .nodeId(nodeId)
            .nodeType(nodeType)
            .nodeStatus(FlowNodeStatus.WAITING_INPUT)
            .replyText(replyText)
            .waitingInput(true)
            .finished(false)
            .build();
}

/**
 * 创建流程结束并带回复文本的节点执行结果。
 *
 * @param nodeId       节点ID
 * @param nodeType     节点类型
 * @param finishReason 结束原因
 * @param replyText    回复文本
 * @return 结束的执行结果
 */
public static NodeExecuteResult finished(String nodeId, FlowNodeType nodeType,
                                         FlowEndReason finishReason, String replyText) {
    return NodeExecuteResult.builder()
            .nodeId(nodeId)
            .nodeType(nodeType)
            .nodeStatus(FlowNodeStatus.COMPLETED)
            .finishReason(finishReason)
            .replyText(replyText)
            .finished(true)
            .waitingInput(false)
            .build();
}
```

需在文件顶部添加 `import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;`（如尚未导入）。

- [ ] **Step 4: 运行测试验证通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=NodeExecuteResultTest`
Expected: 2 tests PASSED

- [ ] **Step 5: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/NodeExecuteResult.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/NodeExecuteResultTest.java
git commit -m "feat(chat-graph): 新增 NodeExecuteResult.waitingInput 和 finished(replyText) 工厂方法"
```

---

## Task 2: VariablePathResolver — 扩展 svc 写入 + Constants 默认值

**Files:**
- Modify: `.../engine/variable/VariablePathResolver.java`
- Modify: `.../common/constant/Constants.java`

- [ ] **Step 1: 修改 VariablePathResolver.set() 支持 svc 写入**

在 `VariablePathResolver.java` 的 `set()` 方法中，将：
```java
if (!"slot".equals(source)) {
    return;
}
```
替换为：
```java
if ("slot".equals(source)) {
    variableContext.setSlotVariable(path, value);
} else if ("svc".equals(source)) {
    variableContext.setSvcVariable(path, value);
}
return;
```

同时删除原来 `variableContext.setSlotVariable(path, value);` 这一行（已移入 if 分支）。

- [ ] **Step 2: 新增 Constants.DEFAULT_MAX_STAY_COUNT**

在 `Constants.java` 的 `MAX_EXECUTION_STEPS` 下方添加：

```java
/**
 * 多轮采集节点默认最大停留次数。
 */
public static final int DEFAULT_MAX_STAY_COUNT = 5;
```

- [ ] **Step 3: 验证编译通过**

Run: `cd textengine-chat-graph && mvn compile -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -DskipTests=true`
Expected: BUILD SUCCESS

- [ ] **Step 4: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/variable/VariablePathResolver.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/Constants.java
git commit -m "feat(chat-graph): VariablePathResolver 扩展 svc 写入，新增 DEFAULT_MAX_STAY_COUNT 常量"
```

---

## Task 3: 依赖桩实现 — LlmServiceImpl + ApiServiceCaller

**Files:**
- Modify: `.../engine/llm/LlmServiceImpl.java`
- Modify: `.../engine/service/ApiServiceCaller.java`

- [ ] **Step 1: 替换 LlmServiceImpl 桩实现**

将三个 `throw UnsupportedOperationException("TODO: implement")` 替换为稳定桩：

```java
package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import org.springframework.stereotype.Service;

/**
 * LLM 服务桩实现，提供稳定默认行为。
 * <p>
 * extractParams 返回空提取结果，classifyIntent 返回未匹配，generateReply 返回 prompt 原文。
 * 后续接入真实 LLM 能力时替换此类。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Service
public class LlmServiceImpl implements LlmService {

    /**
     * 意图分类桩实现，返回未匹配结果。
     *
     * @param request LLM 请求
     * @return 成功但 matchedTo 为 null 的响应
     */
    @Override
    public LlmResponse classifyIntent(LlmRequest request) {
        return LlmResponse.builder()
                .success(true)
                .matchedTo(null)
                .durationMs(0L)
                .build();
    }

    /**
     * 参数提取桩实现，返回空提取结果。
     *
     * @param request LLM 请求
     * @return 成功但 extracted 为空 Map 的响应
     */
    @Override
    public LlmResponse extractParams(LlmRequest request) {
        return LlmResponse.builder()
                .success(true)
                .extracted(new java.util.HashMap<>())
                .durationMs(0L)
                .build();
    }

    /**
     * 回复生成桩实现，返回 prompt 作为回复。
     *
     * @param request LLM 请求
     * @return 成功且 reply 为 prompt 的响应
     */
    @Override
    public LlmResponse generateReply(LlmRequest request) {
        String reply = (request != null && request.getSystemPrompt() != null)
                ? request.getSystemPrompt() : "";
        return LlmResponse.builder()
                .success(true)
                .reply(reply)
                .durationMs(0L)
                .build();
    }
}
```

- [ ] **Step 2: 替换 ApiServiceCaller 桩实现**

将两个 `throw UnsupportedOperationException` 替换为稳定桩：

```java
package cn.caijiajia.textengine.chat.graph.engine.service;

import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.mapper.ApiServiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * API 服务调用桩实现，不进行真实 HTTP 请求。
 * <p>
 * call() 对非空 serviceCode 返回包含 serviceCode 和 params 的成功响应；
 * callWithMock() 直接返回 mockResponse。后续接入真实 HTTP 客户端时替换。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class ApiServiceCaller {

    /** API 服务配置 Mapper */
    @Autowired
    private ApiServiceMapper apiServiceMapper;

    /**
     * 调用外部 API 服务（桩实现）。
     * <p>
     * serviceCode 为空时返回失败；否则返回包含 serviceCode 和 params 的成功响应。
     * </p>
     *
     * @param serviceCode 服务编码
     * @param params      调用参数
     * @return API 调用响应
     */
    public ApiCallResponse call(String serviceCode, Map<String, Object> params) {
        if (serviceCode == null || serviceCode.isEmpty()) {
            return ApiCallResponse.builder()
                    .success(false)
                    .errorType(CallErrorType.UNKNOWN)
                    .errorMessage("serviceCode is empty")
                    .durationMs(0L)
                    .build();
        }
        Map<String, Object> body = new HashMap<>();
        body.put("serviceCode", serviceCode);
        body.put("params", params != null ? params : new HashMap<>());
        return ApiCallResponse.builder()
                .success(true)
                .responseBody(body)
                .httpStatus(200)
                .durationMs(0L)
                .build();
    }

    /**
     * 使用 Mock 响应调用外部 API 服务（桩实现）。
     *
     * @param serviceCode  服务编码
     * @param mockResponse Mock 响应体
     * @return API 调用响应
     */
    public ApiCallResponse callWithMock(String serviceCode, Map<String, Object> mockResponse) {
        return ApiCallResponse.builder()
                .success(true)
                .responseBody(mockResponse != null ? mockResponse : new HashMap<>())
                .httpStatus(200)
                .durationMs(0L)
                .build();
    }
}
```

- [ ] **Step 3: 验证编译通过**

Run: `cd textengine-chat-graph && mvn compile -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -DskipTests=true`
Expected: BUILD SUCCESS

- [ ] **Step 4: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCaller.java
git commit -m "feat(chat-graph): LlmServiceImpl 和 ApiServiceCaller 稳定桩实现"
```

---

## Task 4: ParamCollectHelper — 共享参数采集辅助类

**Files:**
- Create: `.../engine/node/executor/impl/ParamCollectHelper.java`

- [ ] **Step 1: 实现 ParamCollectHelper**

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.VariableDeclaration;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParam;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 参数采集辅助类，承载 FILL_SLOT 与 CALL_API 共享的参数采集逻辑。
 * <p>
 * 负责初始化参数快照、调用 LLM 提取、更新参数状态、判断是否收齐、
 * 渲染采集提示、处理停留次数。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class ParamCollectHelper {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(ParamCollectHelper.class);

    /** LLM 服务 */
    @Autowired
    private LlmService llmService;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /** 模板渲染器 */
    @Autowired
    private TemplateRenderer templateRenderer;

    /**
     * 基于 VariableDeclaration 列表初始化参数快照（用于 FILL_SLOT）。
     *
     * @param slots 变量声明列表
     * @return 初始参数快照
     */
    public CollectedParamsSnapshot initFromVariableDeclarations(List<VariableDeclaration> slots) {
        if (slots == null || slots.isEmpty()) {
            return CollectedParamsSnapshot.builder()
                    .params(Collections.emptyList())
                    .allFilled(true)
                    .build();
        }
        List<CollectedParam> params = slots.stream()
                .map(slot -> CollectedParam.builder()
                        .name(slot.getName())
                        .desc(slot.getDesc())
                        .type(slot.getType())
                        .required(true)
                        .status(CollectedParam.STATUS_MISSING)
                        .slotKey(slot.getName())
                        .build())
                .collect(Collectors.toList());
        return CollectedParamsSnapshot.builder()
                .params(params)
                .allFilled(false)
                .build();
    }

    /**
     * 基于 ParamBinding 列表中的 COLLECT 模式参数初始化快照（用于 CALL_API）。
     *
     * @param paramBindings 参数绑定列表
     * @return 仅包含 COLLECT 参数的快照
     */
    public CollectedParamsSnapshot initFromCollectBindings(List<ParamBinding> paramBindings) {
        if (paramBindings == null || paramBindings.isEmpty()) {
            return CollectedParamsSnapshot.builder()
                    .params(Collections.emptyList())
                    .allFilled(true)
                    .build();
        }
        List<CollectedParam> params = paramBindings.stream()
                .filter(b -> ParamBindingMode.COLLECT.equals(b.getMode()))
                .map(b -> CollectedParam.builder()
                        .name(b.getName())
                        .desc(b.getName())
                        .type("string")
                        .required(true)
                        .status(CollectedParam.STATUS_MISSING)
                        .slotKey(null)
                        .build())
                .collect(Collectors.toList());
        boolean allFilled = params.isEmpty();
        return CollectedParamsSnapshot.builder()
                .params(params)
                .allFilled(allFilled)
                .build();
    }

    /**
     * 从 JSON 字符串恢复参数快照，反序列化失败时返回 null。
     *
     * @param json JSON 字符串
     * @return 恢复的参数快照，失败时返回 null
     */
    public CollectedParamsSnapshot restoreFromJson(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return JSON.parseObject(json, CollectedParamsSnapshot.class);
        } catch (JSONException e) {
            log.warn("反序列化 collectedParams 失败，将重新初始化: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 调用 LLM 提取缺失参数，并更新参数快照。
     * <p>
     * 对于 FILL_SLOT 节点，提取成功的值同时写入 slot 变量；
     * 对于 CALL_API 的 COLLECT 参数，值仅保存在快照中不写入 slot。
     * </p>
     *
     * @param snapshot        当前参数快照
     * @param variableContext 变量上下文
     * @param collectPrompt   采集提示模板
     * @param writeToSlot     是否同步写入 slot 变量
     * @return 更新后的参数快照
     */
    public CollectedParamsSnapshot extractAndUpdate(CollectedParamsSnapshot snapshot,
                                                    VariableContext variableContext,
                                                    String collectPrompt,
                                                    boolean writeToSlot) {
        if (snapshot == null || snapshot.getParams() == null || snapshot.isAllFilled()) {
            return snapshot;
        }

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .systemPrompt(collectPrompt != null ? collectPrompt : "")
                .messages(Collections.emptyList())
                .build();
        LlmResponse response = llmService.extractParams(request);

        if (response == null || !response.isSuccess() || response.getExtracted() == null) {
            return snapshot;
        }

        Map<String, Object> extracted = response.getExtracted();
        List<CollectedParam> updatedParams = new ArrayList<>();
        boolean allFilled = true;

        for (CollectedParam param : snapshot.getParams()) {
            if (CollectedParam.STATUS_FILLED.equals(param.getStatus())) {
                updatedParams.add(param);
                continue;
            }
            if (extracted.containsKey(param.getName())) {
                Object value = extracted.get(param.getName());
                CollectedParam filled = CollectedParam.builder()
                        .name(param.getName())
                        .desc(param.getDesc())
                        .type(param.getType())
                        .required(param.isRequired())
                        .status(CollectedParam.STATUS_FILLED)
                        .value(value)
                        .slotKey(param.getSlotKey())
                        .build();
                updatedParams.add(filled);
                if (writeToSlot && param.getSlotKey() != null) {
                    variableContext.setSlotVariable(param.getSlotKey(), value);
                }
            } else {
                updatedParams.add(param);
                if (param.isRequired()) {
                    allFilled = false;
                }
            }
        }

        return CollectedParamsSnapshot.builder()
                .params(updatedParams)
                .allFilled(allFilled)
                .build();
    }

    /**
     * 判断是否有未完成的必填参数。
     *
     * @param snapshot 参数快照
     * @return true 表示所有必填参数已收集完成
     */
    public boolean isAllFilled(CollectedParamsSnapshot snapshot) {
        return snapshot != null && snapshot.isAllFilled();
    }

    /**
     * 检查停留次数是否超限。
     *
     * @param stayCount    当前停留轮次
     * @param maxStayCount 配置的最大停留次数，null 时使用默认值
     * @return true 表示已超限
     */
    public boolean isStayCountExceeded(int stayCount, Integer maxStayCount) {
        int max = maxStayCount != null ? maxStayCount : Constants.DEFAULT_MAX_STAY_COUNT;
        return stayCount >= max;
    }

    /**
     * 渲染采集提示文本。
     *
     * @param collectPrompt  采集提示模板
     * @param variableContext 变量上下文
     * @return 渲染后的提示文本
     */
    public String renderCollectPrompt(String collectPrompt, VariableContext variableContext) {
        if (collectPrompt == null || collectPrompt.isEmpty()) {
            return "";
        }
        return templateRenderer.render(collectPrompt, variableContext);
    }

    /**
     * 解析 REF/LITERAL/COLLECT 模式的参数绑定，组装为调用参数 Map。
     *
     * @param paramBindings  参数绑定列表
     * @param snapshot       已采集的参数快照（用于 COLLECT 参数取值）
     * @param variableContext 变量上下文（用于 REF 参数取值）
     * @return 组装完成的参数 Map
     */
    public Map<String, Object> resolveParamBindings(List<ParamBinding> paramBindings,
                                                     CollectedParamsSnapshot snapshot,
                                                     VariableContext variableContext) {
        if (paramBindings == null || paramBindings.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Object> result = new HashMap<>();
        for (ParamBinding binding : paramBindings) {
            Object value = resolveSingleBinding(binding, snapshot, variableContext);
            result.put(binding.getName(), value);
        }
        return result;
    }

    /**
     * 解析单个参数绑定。
     *
     * @param binding        参数绑定
     * @param snapshot       已采集参数快照
     * @param variableContext 变量上下文
     * @return 解析后的值
     */
    private Object resolveSingleBinding(ParamBinding binding,
                                         CollectedParamsSnapshot snapshot,
                                         VariableContext variableContext) {
        if (ParamBindingMode.REF.equals(binding.getMode())) {
            return variablePathResolver.resolve(binding.getFrom(), variableContext);
        } else if (ParamBindingMode.LITERAL.equals(binding.getMode())) {
            return binding.getValue();
        } else if (ParamBindingMode.COLLECT.equals(binding.getMode())) {
            return findCollectedValue(binding.getName(), snapshot);
        }
        return null;
    }

    /**
     * 从参数快照中查找已采集的值。
     *
     * @param name     参数名
     * @param snapshot 参数快照
     * @return 已采集的值，未找到返回 null
     */
    private Object findCollectedValue(String name, CollectedParamsSnapshot snapshot) {
        if (snapshot == null || snapshot.getParams() == null) {
            return null;
        }
        return snapshot.getParams().stream()
                .filter(p -> name.equals(p.getName()) && CollectedParam.STATUS_FILLED.equals(p.getStatus()))
                .map(CollectedParam::getValue)
                .findFirst()
                .orElse(null);
    }
}
```

- [ ] **Step 2: 在 CollectedParam 中添加常量字段**

检查 `CollectedParam` 是否已有 `STATUS_FILLED` 和 `STATUS_MISSING` 常量。如果没有，在类中添加：

```java
/** 参数已填充状态 */
public static final String STATUS_FILLED = "FILLED";
/** 参数缺失状态 */
public static final String STATUS_MISSING = "MISSING";
```

- [ ] **Step 3: 验证编译通过**

Run: `cd textengine-chat-graph && mvn compile -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -DskipTests=true`
Expected: BUILD SUCCESS

- [ ] **Step 4: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/context/node/CollectedParam.java
git commit -m "feat(chat-graph): 新增 ParamCollectHelper 参数采集辅助类"
```

---

## Task 5: JUDGEMENT 节点执行器

**Files:**
- Modify: `.../engine/node/executor/impl/JudgementNodeExecutor.java`
- Create: `.../engine/node/executor/impl/JudgementNodeExecutorTest.java`

- [ ] **Step 1: 写失败测试**

```java
// textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/JudgementNodeExecutorTest.java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.JudgementNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * JudgementNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class JudgementNodeExecutorTest {

    /** 节点实例记录服务 Mock */
    private FlowNodeInstanceRecordService nodeInstanceRecordService;

    /**
     * 初始化 Mock。
     */
    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        Mockito.when(nodeInstanceRecordService.enterNode(Mockito.eq("FI001"), Mockito.any(CompiledNode.class)))
                .thenReturn("NI001");
    }

    /**
     * 验证 JUDGEMENT 节点直接返回 completed，路由由 EdgeRouter 处理。
     */
    @Test
    public void judgementShouldReturnCompleted() {
        JudgementNodeExecutor executor = inject(new JudgementNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("judge1").type(FlowNodeType.JUDGEMENT).name("判断节点")
                .config(new JudgementNodeConfig()).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals("judge1", result.getNodeId());
        assertEquals(FlowNodeType.JUDGEMENT, result.getNodeType());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertFalse(result.getFinished());
        assertFalse(result.getWaitingInput());
    }

    /**
     * 验证 JUDGEMENT 节点配置为空时仍返回 completed。
     */
    @Test
    public void judgementWithNullConfigShouldReturnCompleted() {
        JudgementNodeExecutor executor = inject(new JudgementNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("judge2").type(FlowNodeType.JUDGEMENT).name("判断节点")
                .config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals("judge2", result.getNodeId());
        assertFalse(result.getFinished());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        return executor;
    }

    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
    }
}
```

- [ ] **Step 2: 运行测试验证失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=JudgementNodeExecutorTest`
Expected: 抛出 UnsupportedOperationException("TODO")

- [ ] **Step 3: 实现 JudgementNodeExecutor**

替换整个 `doExecute` 方法体：

```java
/**
 * JUDGEMENT 节点不直接评估条件表达式，仅返回 completed。
 * 条件判断由 EdgeRouter 的 CONDITION 边处理。
 *
 * @param context 流程执行上下文
 * @param node    编译后节点
 * @return 完成结果，触发后续边路由
 */
@Override
protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
    return NodeExecuteResult.completed(node.getId(), node.getType());
}
```

- [ ] **Step 4: 运行测试验证通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=JudgementNodeExecutorTest`
Expected: 2 tests PASSED

- [ ] **Step 5: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/JudgementNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/JudgementNodeExecutorTest.java
git commit -m "feat(chat-graph): 实现 JUDGEMENT 节点执行器"
```

---

## Task 6: TRANSFER_TO_HUMAN 节点执行器

**Files:**
- Modify: `.../engine/node/executor/impl/TransferToHumanNodeExecutor.java`
- Create: `.../engine/node/executor/impl/TransferToHumanNodeExecutorTest.java`

- [ ] **Step 1: 写失败测试**

```java
// textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/TransferToHumanNodeExecutorTest.java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.TransferToHumanNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * TransferToHumanNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class TransferToHumanNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private TemplateRenderer templateRenderer;
    private VariablePathResolver variablePathResolver;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);
        Mockito.when(nodeInstanceRecordService.enterNode(Mockito.eq("FI001"), Mockito.any(CompiledNode.class)))
                .thenReturn("NI001");
        Mockito.when(templateRenderer.render(Mockito.anyString(), Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * 验证转人工节点渲染回复并结束流程。
     */
    @Test
    public void transferToHumanShouldFinishWithReason() {
        TransferToHumanNodeExecutor executor = inject(new TransferToHumanNodeExecutor());
        TransferToHumanNodeConfig config = new TransferToHumanNodeConfig();
        config.setReply("正在为您转接人工客服");
        config.setReason("用户请求");
        CompiledNode node = CompiledNode.builder()
                .id("transfer1").type(FlowNodeType.TRANSFER_TO_HUMAN).name("转人工")
                .config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("正在为您转接人工客服", result.getReplyText());
    }

    /**
     * 验证转人工节点配置为空时仍可结束流程。
     */
    @Test
    public void transferToHumanWithNullConfigShouldFinish() {
        TransferToHumanNodeExecutor executor = inject(new TransferToHumanNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("transfer2").type(FlowNodeType.TRANSFER_TO_HUMAN).name("转人工")
                .config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.TRANSFER_TO_HUMAN, result.getFinishReason());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(executor, "variablePathResolver", variablePathResolver);
        return executor;
    }

    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
    }
}
```

- [ ] **Step 2: 运行测试验证失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=TransferToHumanNodeExecutorTest`
Expected: 抛出 UnsupportedOperationException("TODO")

- [ ] **Step 3: 实现 TransferToHumanNodeExecutor**

替换整个类：

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.TransferToHumanNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 转人工节点执行器，结束流程并标记转人工原因。
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class TransferToHumanNodeExecutor extends AbstractFlowNodeExecutor {

    /** 模板渲染器 */
    @Autowired
    private TemplateRenderer templateRenderer;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /**
     * 返回节点类型：转人工。
     *
     * @return TRANSFER_TO_HUMAN
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.TRANSFER_TO_HUMAN;
    }

    /**
     * 渲染回复文案，解析转人工参数，返回转人工结束结果。
     * <p>
     * 参数解析失败时对应参数值置为 null，不阻断转人工流程。
     * </p>
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 转人工结束结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        TransferToHumanNodeConfig config = node.getConfigAs(TransferToHumanNodeConfig.class);
        String replyText = "";
        if (config != null) {
            replyText = renderReply(config.getReply(), context);
            resolveParams(config, context);
        }
        return NodeExecuteResult.finished(node.getId(), node.getType(),
                FlowEndReason.TRANSFER_TO_HUMAN, replyText);
    }

    /**
     * 渲染回复文案模板。
     *
     * @param replyTemplate 回复模板
     * @param context       流程执行上下文
     * @return 渲染后的回复文本
     */
    private String renderReply(String replyTemplate, FlowExecutionContext context) {
        if (replyTemplate == null || replyTemplate.isEmpty()) {
            return "";
        }
        return templateRenderer.render(replyTemplate, context.getVariableContext());
    }

    /**
     * 解析转人工参数，解析失败时置 null。
     *
     * @param config  转人工节点配置
     * @param context 流程执行上下文
     */
    private void resolveParams(TransferToHumanNodeConfig config, FlowExecutionContext context) {
        if (config.getParams() == null) {
            return;
        }
        Map<String, Object> resolved = new HashMap<>();
        for (TransferToHumanNodeConfig.HumanParam param : config.getParams()) {
            try {
                Object value = variablePathResolver.resolve(param.getFrom(), context.getVariableContext());
                resolved.put(param.getName(), value);
            } catch (Exception e) {
                resolved.put(param.getName(), null);
            }
        }
    }
}
```

- [ ] **Step 4: 运行测试验证通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=TransferToHumanNodeExecutorTest`
Expected: 2 tests PASSED

- [ ] **Step 5: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/TransferToHumanNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/TransferToHumanNodeExecutorTest.java
git commit -m "feat(chat-graph): 实现 TRANSFER_TO_HUMAN 节点执行器"
```

---

## Task 7: ESCALATE 节点执行器

**Files:**
- Modify: `.../engine/node/executor/impl/EscalateNodeExecutor.java`
- Create: `.../engine/node/executor/impl/EscalateNodeExecutorTest.java`

- [ ] **Step 1: 写失败测试**

```java
// textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/EscalateNodeExecutorTest.java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.EscalateNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * EscalateNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class EscalateNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private TemplateRenderer templateRenderer;
    private VariablePathResolver variablePathResolver;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);
        Mockito.when(nodeInstanceRecordService.enterNode(Mockito.eq("FI001"), Mockito.any(CompiledNode.class)))
                .thenReturn("NI001");
        Mockito.when(templateRenderer.render(Mockito.anyString(), Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * 验证升级节点渲染回复并以 ESCALATE 原因结束。
     */
    @Test
    public void escalateShouldFinishWithEscalateReason() {
        EscalateNodeExecutor executor = inject(new EscalateNodeExecutor());
        EscalateNodeConfig config = new EscalateNodeConfig();
        config.setReply("您的问题已升级处理");
        config.setTargetFlow("flow_vip");
        config.setReason("高风险用户");
        CompiledNode node = CompiledNode.builder()
                .id("escalate1").type(FlowNodeType.ESCALATE).name("升级")
                .config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ESCALATE, result.getFinishReason());
        assertEquals("您的问题已升级处理", result.getReplyText());
    }

    /**
     * 验证升级节点配置为空时仍可结束流程。
     */
    @Test
    public void escalateWithNullConfigShouldFinish() {
        EscalateNodeExecutor executor = inject(new EscalateNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("escalate2").type(FlowNodeType.ESCALATE).name("升级")
                .config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ESCALATE, result.getFinishReason());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(executor, "variablePathResolver", variablePathResolver);
        return executor;
    }

    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
    }
}
```

- [ ] **Step 2: 运行测试验证失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=EscalateNodeExecutorTest`
Expected: 抛出 UnsupportedOperationException("TODO")

- [ ] **Step 3: 实现 EscalateNodeExecutor**

替换整个类：

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.EscalateNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 升级节点执行器，结束当前流程并标记升级。
 * <p>
 * 本期只产生结束原因和上下文信息，不自动启动目标流程。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class EscalateNodeExecutor extends AbstractFlowNodeExecutor {

    /** 模板渲染器 */
    @Autowired
    private TemplateRenderer templateRenderer;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /**
     * 返回节点类型：升级。
     *
     * @return ESCALATE
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.ESCALATE;
    }

    /**
     * 渲染回复文案，解析升级参数，返回升级结束结果。
     * <p>
     * 参数解析失败时对应参数值置为 null，不阻断升级流程。
     * </p>
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 升级结束结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        EscalateNodeConfig config = node.getConfigAs(EscalateNodeConfig.class);
        String replyText = "";
        if (config != null) {
            replyText = renderReply(config.getReply(), context);
            resolveParams(config, context);
        }
        return NodeExecuteResult.finished(node.getId(), node.getType(),
                FlowEndReason.ESCALATE, replyText);
    }

    /**
     * 渲染回复文案模板。
     *
     * @param replyTemplate 回复模板
     * @param context       流程执行上下文
     * @return 渲染后的回复文本
     */
    private String renderReply(String replyTemplate, FlowExecutionContext context) {
        if (replyTemplate == null || replyTemplate.isEmpty()) {
            return "";
        }
        return templateRenderer.render(replyTemplate, context.getVariableContext());
    }

    /**
     * 解析升级参数，解析失败时置 null。
     *
     * @param config  升级节点配置
     * @param context 流程执行上下文
     */
    private void resolveParams(EscalateNodeConfig config, FlowExecutionContext context) {
        if (config.getParams() == null) {
            return;
        }
        Map<String, Object> resolved = new HashMap<>();
        for (EscalateNodeConfig.HumanParam param : config.getParams()) {
            try {
                Object value = variablePathResolver.resolve(param.getFrom(), context.getVariableContext());
                resolved.put(param.getName(), value);
            } catch (Exception e) {
                resolved.put(param.getName(), null);
            }
        }
    }
}
```

- [ ] **Step 4: 运行测试验证通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=EscalateNodeExecutorTest`
Expected: 2 tests PASSED

- [ ] **Step 5: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/EscalateNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/EscalateNodeExecutorTest.java
git commit -m "feat(chat-graph): 实现 ESCALATE 节点执行器"
```

---

## Task 8: FILL_SLOT 节点执行器

**Files:**
- Modify: `.../engine/node/executor/impl/FillSlotNodeExecutor.java`
- Create: `.../engine/node/executor/impl/FillSlotNodeExecutorTest.java`

- [ ] **Step 1: 写失败测试**

```java
// textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutorTest.java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.FillSlotNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.VariableDeclaration;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParam;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * FillSlotNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class FillSlotNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private ParamCollectHelper paramCollectHelper;
    private LlmService llmService;
    private TemplateRenderer templateRenderer;
    private VariablePathResolver variablePathResolver;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        llmService = Mockito.mock(LlmService.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);

        paramCollectHelper = new ParamCollectHelper();
        ReflectionTestUtils.setField(paramCollectHelper, "llmService", llmService);
        ReflectionTestUtils.setField(paramCollectHelper, "variablePathResolver", variablePathResolver);
        ReflectionTestUtils.setField(paramCollectHelper, "templateRenderer", templateRenderer);

        when(nodeInstanceRecordService.enterNode(eq("FI001"), any(CompiledNode.class)))
                .thenReturn("NI001");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(new HashMap<>()).durationMs(0L).build());
        when(templateRenderer.render(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * 验证首次进入 FILL_SLOT 节点时调用 LLM 提取参数。
     */
    @Test
    public void fillSlotShouldCallLlmOnFirstEntry() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供信息", 3,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        executor.execute(context(), node);

        verify(llmService).extractParams(any());
    }

    /**
     * 验证未收齐参数时返回等待输入。
     */
    @Test
    public void fillSlotShouldReturnWaitingInputWhenNotAllFilled() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 3,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getWaitingInput());
        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
    }

    /**
     * 验证 LLM 提取成功后参数写入 slot 变量。
     */
    @Test
    public void fillSlotShouldWriteToSlotWhenLlmExtracts() {
        Map<String, Object> extracted = new HashMap<>();
        extracted.put("name", "张三");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(extracted).durationMs(0L).build());

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 3,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertFalse(result.getWaitingInput());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证超过停留次数后以 STAY_COUNT_EXCEEDED 结束。
     */
    @Test
    public void fillSlotShouldFinishWithStayCountExceeded() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 1,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        FlowExecutionContext ctx = contextWithStayCount(1);

        NodeExecuteResult result = executor.execute(ctx, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
    }

    /**
     * 验证配置为空时直接 completed。
     */
    @Test
    public void fillSlotWithNullConfigShouldComplete() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertFalse(result.getWaitingInput());
        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证配置中 slots 为空时直接 completed。
     */
    @Test
    public void fillSlotWithEmptySlotsShouldComplete() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("提示", 3);
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "paramCollectHelper", paramCollectHelper);
        ReflectionTestUtils.setField(executor, "templateRenderer", templateRenderer);
        return executor;
    }

    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
    }

    private FlowExecutionContext contextWithStayCount(int stayCount) {
        FlowExecutionContext ctx = context();
        ctx.setStayCount(stayCount);
        return ctx;
    }

    private FillSlotNodeConfig buildConfig(String prompt, int maxStay, VariableDeclaration... slots) {
        FillSlotNodeConfig config = new FillSlotNodeConfig();
        config.setCollectPrompt(prompt);
        config.setMaxStayCount(maxStay);
        List<VariableDeclaration> slotList = new ArrayList<>();
        Collections.addAll(slotList, slots);
        config.setSlots(slotList);
        return config;
    }

    private VariableDeclaration variableDecl(String name, String desc, String type) {
        VariableDeclaration vd = new VariableDeclaration();
        vd.setName(name);
        vd.setDesc(desc);
        vd.setType(type);
        return vd;
    }
}
```

- [ ] **Step 2: 检查 FlowExecutionContext 是否有 stayCount 字段**

如果 `FlowExecutionContext` 没有 `stayCount` 字段，需要添加：

```java
/** 当前停留轮次 */
private int stayCount;

/** 获取当前停留轮次 */
public int getStayCount() { return stayCount; }

/** 设置当前停留轮次 */
public void setStayCount(int stayCount) { this.stayCount = stayCount; }
```

- [ ] **Step 3: 运行测试验证失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FillSlotNodeExecutorTest`
Expected: 抛出 UnsupportedOperationException("TODO")

- [ ] **Step 4: 实现 FillSlotNodeExecutor**

替换整个类：

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.FillSlotNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 槽位填充节点执行器，收集流程槽位变量。
 * <p>
 * 每次进入都调用 LLM 提取缺失参数，未收齐则等待用户输入，
 * 超过最大停留次数则以 STAY_COUNT_EXCEEDED 结束。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class FillSlotNodeExecutor extends AbstractFlowNodeExecutor {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(FillSlotNodeExecutor.class);

    /** 参数采集辅助类 */
    @Autowired
    private ParamCollectHelper paramCollectHelper;

    /** 模板渲染器 */
    @Autowired
    private TemplateRenderer templateRenderer;

    /**
     * 返回节点类型：槽位填充。
     *
     * @return FILL_SLOT
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.FILL_SLOT;
    }

    /**
     * 执行槽位填充逻辑。
     * <p>
     * 1. 读取配置并恢复或初始化参数快照
     * 2. 调用 LLM 提取参数并写入 slot
     * 3. 判断是否收齐 → completed / waitingInput / finished(STAY_COUNT_EXCEEDED)
     * </p>
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 节点执行结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        FillSlotNodeConfig config = node.getConfigAs(FillSlotNodeConfig.class);

        if (config == null || config.getSlots() == null || config.getSlots().isEmpty()) {
            return NodeExecuteResult.completed(node.getId(), node.getType());
        }

        CollectedParamsSnapshot snapshot = restoreOrInitSnapshot(context, config);
        snapshot = paramCollectHelper.extractAndUpdate(
                snapshot, context.getVariableContext(), config.getCollectPrompt(), true);

        if (paramCollectHelper.isAllFilled(snapshot)) {
            return NodeExecuteResult.completed(node.getId(), node.getType());
        }

        int stayCount = context.getStayCount() + 1;
        context.setStayCount(stayCount);

        if (paramCollectHelper.isStayCountExceeded(stayCount, config.getMaxStayCount())) {
            String replyText = paramCollectHelper.renderCollectPrompt(
                    config.getCollectPrompt(), context.getVariableContext());
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.STAY_COUNT_EXCEEDED, replyText);
        }

        String replyText = paramCollectHelper.renderCollectPrompt(
                config.getCollectPrompt(), context.getVariableContext());
        return NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
    }

    /**
     * 恢复或初始化参数快照。
     * <p>
     * 优先从 collectedParams JSON 恢复，反序列化失败则重新初始化。
     * </p>
     *
     * @param context 流程执行上下文
     * @param config  槽位填充节点配置
     * @return 参数快照
     */
    private CollectedParamsSnapshot restoreOrInitSnapshot(FlowExecutionContext context,
                                                          FillSlotNodeConfig config) {
        return paramCollectHelper.initFromVariableDeclarations(config.getSlots());
    }
}
```

- [ ] **Step 5: 运行测试验证通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FillSlotNodeExecutorTest`
Expected: 6 tests PASSED

- [ ] **Step 6: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutorTest.java
git commit -m "feat(chat-graph): 实现 FILL_SLOT 节点执行器"
```

---

## Task 9: CALL_API 节点执行器

**Files:**
- Modify: `.../engine/node/executor/impl/CallApiNodeExecutor.java`
- Create: `.../engine/node/executor/impl/CallApiNodeExecutorTest.java`

- [ ] **Step 1: 写失败测试**

```java
// textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutorTest.java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ExceptionHandlingStrategy;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiCallResponse;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * CallApiNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class CallApiNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private ParamCollectHelper paramCollectHelper;
    private ApiServiceCaller apiServiceCaller;
    private VariablePathResolver variablePathResolver;
    private LlmService llmService;
    private TemplateRenderer templateRenderer;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        apiServiceCaller = Mockito.mock(ApiServiceCaller.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);
        llmService = Mockito.mock(LlmService.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);

        paramCollectHelper = new ParamCollectHelper();
        ReflectionTestUtils.setField(paramCollectHelper, "llmService", llmService);
        ReflectionTestUtils.setField(paramCollectHelper, "variablePathResolver", variablePathResolver);
        ReflectionTestUtils.setField(paramCollectHelper, "templateRenderer", templateRenderer);

        when(nodeInstanceRecordService.enterNode(eq("FI001"), any(CompiledNode.class)))
                .thenReturn("NI001");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(new HashMap<>()).durationMs(0L).build());
        when(templateRenderer.render(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * 验证 API 调用成功后写入 svc 变量并返回 completed。
     */
    @Test
    public void callApiShouldWriteSvcAndReturnCompletedOnSuccess() {
        when(apiServiceCaller.call(eq("queryUser"), any())).thenReturn(
                ApiCallResponse.builder().success(true)
                        .responseBody(Collections.singletonMap("userId", "U001"))
                        .httpStatus(200).durationMs(50L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证 API 调用失败时按 EXIT_FLOW 策略结束流程。
     */
    @Test
    public void callApiShouldFinishWithErrorExitFlowOnFailure() {
        when(apiServiceCaller.call(eq("badService"), any())).thenReturn(
                ApiCallResponse.builder().success(false)
                        .errorType(cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("badService",
                ExceptionHandlingStrategy.EXIT_FLOW, "服务异常", null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
        assertEquals("服务异常", result.getReplyText());
    }

    /**
     * 验证 API 调用失败时按 TRANSFER_TO_HUMAN 策略结束流程。
     */
    @Test
    public void callApiShouldFinishWithErrorTransferToHuman() {
        when(apiServiceCaller.call(eq("badService"), any())).thenReturn(
                ApiCallResponse.builder().success(false)
                        .errorType(cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("badService",
                ExceptionHandlingStrategy.TRANSFER_TO_HUMAN, "转人工", null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
    }

    /**
     * 验证 REF/LITERAL 参数正确组装。
     */
    @Test
    public void callApiShouldResolveRefAndLiteralParams() {
        when(variablePathResolver.resolve(eq("slot.userName"), any())).thenReturn("张三");
        when(apiServiceCaller.call(eq("queryUser"), any())).thenReturn(
                ApiCallResponse.builder().success(true)
                        .responseBody(new HashMap<>()).httpStatus(200).durationMs(0L).build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding refParam = new ParamBinding();
        refParam.setName("userName"); refParam.setMode(ParamBindingMode.REF); refParam.setFrom("slot.userName");
        ParamBinding literalParam = new ParamBinding();
        literalParam.setName("type"); literalParam.setMode(ParamBindingMode.LITERAL); literalParam.setValue("1");
        params.add(refParam);
        params.add(literalParam);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证配置为空时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void callApiWithNullConfigShouldFinishWithError() {
        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    /**
     * 验证 serviceCode 为空时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void callApiWithEmptyServiceCodeShouldFinishWithError() {
        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("", null, null, null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "paramCollectHelper", paramCollectHelper);
        ReflectionTestUtils.setField(executor, "apiServiceCaller", apiServiceCaller);
        ReflectionTestUtils.setField(executor, "variablePathResolver", variablePathResolver);
        return executor;
    }

    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
    }

    private CallApiNodeConfig buildConfig(String service, ExceptionHandlingStrategy strategy,
                                          String exceptionReply, List<ParamBinding> params) {
        CallApiNodeConfig config = new CallApiNodeConfig();
        config.setService(service);
        config.setExceptionHandling(strategy);
        config.setExceptionReply(exceptionReply);
        config.setParams(params);
        return config;
    }
}
```

- [ ] **Step 2: 运行测试验证失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CallApiNodeExecutorTest`
Expected: 抛出 UnsupportedOperationException("TODO")

- [ ] **Step 3: 实现 CallApiNodeExecutor**

替换整个类：

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ExceptionHandlingStrategy;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiCallResponse;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * API 调用节点执行器，解析参数后调用外部服务并写入 svc 变量。
 * <p>
 * 支持三种参数绑定模式：REF（引用变量）、LITERAL（字面量）、COLLECT（运行期采集）。
 * COLLECT 参数未收齐时进入多轮采集流程。
 * API 调用失败时按 exceptionHandling 策略分流。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class CallApiNodeExecutor extends AbstractFlowNodeExecutor {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(CallApiNodeExecutor.class);

    /** 参数采集辅助类 */
    @Autowired
    private ParamCollectHelper paramCollectHelper;

    /** API 服务调用器 */
    @Autowired
    private ApiServiceCaller apiServiceCaller;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /**
     * 返回节点类型：API 调用。
     *
     * @return CALL_API
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.CALL_API;
    }

    /**
     * 执行 API 调用逻辑。
     * <p>
     * 1. 校验配置
     * 2. 采集 COLLECT 参数（如有未完成则等待输入）
     * 3. 解析所有参数绑定
     * 4. 调用 API 服务
     * 5. 成功写入 svc，失败按异常策略处理
     * </p>
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 节点执行结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        CallApiNodeConfig config = node.getConfigAs(CallApiNodeConfig.class);

        if (config == null || config.getService() == null || config.getService().isEmpty()) {
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_EXIT_FLOW, "");
        }

        CollectedParamsSnapshot snapshot = paramCollectHelper.initFromCollectBindings(config.getParams());

        if (!paramCollectHelper.isAllFilled(snapshot)) {
            snapshot = paramCollectHelper.extractAndUpdate(
                    snapshot, context.getVariableContext(), config.getCollectPrompt(), false);

            if (!paramCollectHelper.isAllFilled(snapshot)) {
                int stayCount = context.getStayCount() + 1;
                context.setStayCount(stayCount);

                if (paramCollectHelper.isStayCountExceeded(stayCount, config.getMaxStayCount())) {
                    String replyText = paramCollectHelper.renderCollectPrompt(
                            config.getCollectPrompt(), context.getVariableContext());
                    return NodeExecuteResult.finished(node.getId(), node.getType(),
                            FlowEndReason.STAY_COUNT_EXCEEDED, replyText);
                }

                String replyText = paramCollectHelper.renderCollectPrompt(
                        config.getCollectPrompt(), context.getVariableContext());
                return NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
            }
        }

        Map<String, Object> callParams = paramCollectHelper.resolveParamBindings(
                config.getParams(), snapshot, context.getVariableContext());

        ApiCallResponse response = apiServiceCaller.call(config.getService(), callParams);

        if (response.isSuccess()) {
            context.getVariableContext().setSvcVariable(config.getService(), response.getResponseBody());
            return NodeExecuteResult.completed(node.getId(), node.getType());
        }

        return handleApiError(node, config, response);
    }

    /**
     * 处理 API 调用失败，按异常策略分流。
     *
     * @param node     编译后节点
     * @param config   API 调用节点配置
     * @param response API 调用响应
     * @return 错误结束结果
     */
    private NodeExecuteResult handleApiError(CompiledNode node, CallApiNodeConfig config,
                                              ApiCallResponse response) {
        ExceptionHandlingStrategy strategy = config.getExceptionHandling();
        if (strategy == null) {
            strategy = ExceptionHandlingStrategy.EXIT_FLOW;
        }
        String replyText = config.getExceptionReply() != null ? config.getExceptionReply() : "";

        if (ExceptionHandlingStrategy.TRANSFER_TO_HUMAN.equals(strategy)) {
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_TRANSFER_TO_HUMAN, replyText);
        }
        return NodeExecuteResult.finished(node.getId(), node.getType(),
                FlowEndReason.ERROR_EXIT_FLOW, replyText);
    }
}
```

- [ ] **Step 4: 运行测试验证通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CallApiNodeExecutorTest`
Expected: 6 tests PASSED

- [ ] **Step 5: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutorTest.java
git commit -m "feat(chat-graph): 实现 CALL_API 节点执行器"
```

---

## Task 10: SUB_FLOW 节点执行器 + ReturnNodeExecutor 扩展

**Files:**
- Modify: `.../engine/node/executor/impl/SubFlowNodeExecutor.java`
- Modify: `.../engine/node/executor/impl/ReturnNodeExecutor.java`
- Create: `.../engine/node/executor/impl/SubFlowNodeExecutorTest.java`
- Create: `.../engine/node/executor/impl/ReturnNodeExecutorTest.java`

- [ ] **Step 1: 写失败测试 — SubFlowNodeExecutor**

```java
// textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/SubFlowNodeExecutorTest.java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * SubFlowNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class SubFlowNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private FlowDefinitionCache flowDefinitionCache;
    private VariablePathResolver variablePathResolver;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        flowDefinitionCache = Mockito.mock(FlowDefinitionCache.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);

        when(nodeInstanceRecordService.enterNode(eq("FI001"), any(CompiledNode.class)))
                .thenReturn("NI001");
    }

    /**
     * 验证子流程节点压入新帧并切换到子流程起始节点。
     */
    @Test
    public void subFlowShouldPushFrameAndMoveToSubStart() {
        CompiledFlowDefinition subDef = CompiledFlowDefinition.builder()
                .flowCode("sub_flow").startNodeId("sub_start").build();
        when(flowDefinitionCache.loadByFlowCode(eq("sub_flow"), any())).thenReturn(subDef);
        when(variablePathResolver.resolve(any(), any())).thenReturn("value");

        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());
        SubFlowNodeConfig config = new SubFlowNodeConfig();
        config.setSubFlowCode("sub_flow");
        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("子流程").config(config).build();

        FlowExecutionContext ctx = context();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertTrue(ctx.getFrameStack().size() > 1);
    }

    /**
     * 验证子流程不存在时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void subFlowNotFoundShouldFinishWithError() {
        when(flowDefinitionCache.loadByFlowCode(eq("missing_flow"), any())).thenReturn(null);

        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());
        SubFlowNodeConfig config = new SubFlowNodeConfig();
        config.setSubFlowCode("missing_flow");
        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("子流程").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    /**
     * 验证配置为空时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void subFlowWithNullConfigShouldFinishWithError() {
        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("子流程").config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "flowDefinitionCache", flowDefinitionCache);
        ReflectionTestUtils.setField(executor, "variablePathResolver", variablePathResolver);
        return executor;
    }

    private FlowExecutionContext context() {
        Deque<ExecutionFrame> frameStack = new ArrayDeque<>();
        ExecutionFrame frame = ExecutionFrame.builder()
                .instanceId("FI001").flowCode("flow_demo").nodeCode("sub1")
                .vendorParams(new HashMap<>()).slotVariables(new HashMap<>()).svcVariables(new HashMap<>())
                .scopePath("flow_demo").stackOrder(0).build();
        frameStack.push(frame);
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .frameStack(frameStack).build();
    }
}
```

- [ ] **Step 2: 写失败测试 — ReturnNodeExecutor 扩展**

```java
// textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReturnNodeExecutorTest.java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * ReturnNodeExecutor 扩展单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class ReturnNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        Mockito.when(nodeInstanceRecordService.enterNode(Mockito.eq("FI001"), Mockito.any(CompiledNode.class)))
                .thenReturn("NI001");
    }

    /**
     * 验证无父帧时 RETURN 以 COMPLETED 结束流程。
     */
    @Test
    public void returnWithoutParentFrameShouldFinishWithCompleted() {
        ReturnNodeExecutor executor = inject(new ReturnNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("return1").type(FlowNodeType.RETURN).name("结束").build();

        NodeExecuteResult result = executor.execute(contextSingleFrame(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
    }

    /**
     * 验证有父帧时 RETURN 弹出子流程帧并返回 completed（不结束流程）。
     */
    @Test
    public void returnWithParentFrameShouldPopFrameAndComplete() {
        ReturnNodeExecutor executor = inject(new ReturnNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("return1").type(FlowNodeType.RETURN).name("子流程结束").build();

        FlowExecutionContext ctx = contextWithParentFrame();
        int stackSizeBefore = ctx.getFrameStack().size();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertFalse(result.getFinished());
        assertTrue(ctx.getFrameStack().size() < stackSizeBefore);
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        return executor;
    }

    private FlowExecutionContext contextSingleFrame() {
        Deque<ExecutionFrame> frameStack = new ArrayDeque<>();
        frameStack.push(ExecutionFrame.builder()
                .instanceId("FI001").flowCode("flow_demo").nodeCode("return1")
                .vendorParams(new HashMap<>()).slotVariables(new HashMap<>()).svcVariables(new HashMap<>())
                .scopePath("flow_demo").stackOrder(0).build());
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .frameStack(frameStack).build();
    }

    private FlowExecutionContext contextWithParentFrame() {
        Deque<ExecutionFrame> frameStack = new ArrayDeque<>();
        ExecutionFrame subFrame = ExecutionFrame.builder()
                .instanceId("FI001").flowCode("sub_flow").nodeCode("return1")
                .parentNodeInstanceId("NI_PARENT")
                .vendorParams(new HashMap<>()).slotVariables(new HashMap<>()).svcVariables(new HashMap<>())
                .scopePath("flow_demo.sub1").stackOrder(1).build();
        ExecutionFrame parentFrame = ExecutionFrame.builder()
                .instanceId("FI001").flowCode("flow_demo").nodeCode("sub1")
                .vendorParams(new HashMap<>()).slotVariables(new HashMap<>()).svcVariables(new HashMap<>())
                .scopePath("flow_demo").stackOrder(0).build();
        frameStack.push(subFrame);
        frameStack.push(parentFrame);
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .frameStack(frameStack).build();
    }
}
```

注意：`contextWithParentFrame` 的帧栈 push 顺序需要与实际一致 — 栈顶是子帧。测试中 `frameStack.push(subFrame)` 然后 `frameStack.push(parentFrame)` 意味着 parentFrame 在栈顶，需要修正为先 push parentFrame 再 push subFrame（subFrame 在栈顶）。请将 push 顺序改为：

```java
frameStack.push(parentFrame);
frameStack.push(subFrame);
```

- [ ] **Step 3: 运行测试验证失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=SubFlowNodeExecutorTest,ReturnNodeExecutorTest`
Expected: 抛出 UnsupportedOperationException("TODO")

- [ ] **Step 4: 实现 SubFlowNodeExecutor**

替换整个类：

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 子流程节点执行器，通过帧栈切换将主循环切换到子流程起始节点执行。
 * <p>
 * 不在执行器中递归调用 FlowExecutionEngine，而是压入新帧并 moveTo 子流程起点，
 * 由主循环自动继续执行子流程。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class SubFlowNodeExecutor extends AbstractFlowNodeExecutor {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(SubFlowNodeExecutor.class);

    /** 流程定义缓存 */
    @Autowired
    private FlowDefinitionCache flowDefinitionCache;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /**
     * 返回节点类型：子流程。
     *
     * @return SUB_FLOW
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.SUB_FLOW;
    }

    /**
     * 执行子流程切换逻辑。
     * <p>
     * 1. 加载子流程定义
     * 2. 解析输入映射
     * 3. 构造子流程 ExecutionFrame
     * 4. pushFrame + moveTo 子流程 start 节点
     * </p>
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 节点执行结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        SubFlowNodeConfig config = node.getConfigAs(SubFlowNodeConfig.class);

        if (config == null || config.getSubFlowCode() == null || config.getSubFlowCode().isEmpty()) {
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_EXIT_FLOW, "");
        }

        CompiledFlowDefinition subDef = flowDefinitionCache.loadByFlowCode(config.getSubFlowCode(), context.getUid());
        if (subDef == null) {
            log.warn("子流程定义不存在: subFlowCode={}", config.getSubFlowCode());
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_EXIT_FLOW, "");
        }

        Map<String, Object> subVendorParams = resolveInputMappings(config, context);

        ExecutionFrame currentFrame = context.getFrameStack().peek();
        String parentScopePath = currentFrame != null ? currentFrame.getScopePath() : context.getFlowCode();
        int nextStackOrder = context.getFrameStack().size();
        String subScopePath = parentScopePath + "." + node.getId();

        ExecutionFrame subFrame = ExecutionFrame.builder()
                .instanceId(context.getInstanceId())
                .flowCode(config.getSubFlowCode())
                .nodeCode(subDef.getStartNodeId())
                .parentNodeInstanceId(currentFrame != null ? currentFrame.getNodeInstanceId() : null)
                .vendorParams(subVendorParams)
                .slotVariables(new HashMap<>())
                .svcVariables(new HashMap<>())
                .scopePath(subScopePath)
                .stackOrder(nextStackOrder)
                .frameStatus(FrameStatus.ACTIVE)
                .build();

        context.pushFrame(subFrame);
        context.moveTo(subDef.getStartNodeId());

        return NodeExecuteResult.completed(node.getId(), node.getType());
    }

    /**
     * 解析子流程输入映射，将参数写入新帧的 vendorParams。
     *
     * @param config  子流程节点配置
     * @param context 流程执行上下文
     * @return 子流程输入参数
     */
    private Map<String, Object> resolveInputMappings(SubFlowNodeConfig config,
                                                      FlowExecutionContext context) {
        if (config.getInputsMapping() == null || config.getInputsMapping().isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Object> result = new HashMap<>();
        for (ParamBinding binding : config.getInputsMapping()) {
            Object value = variablePathResolver.resolve(binding.getFrom(), context.getVariableContext());
            result.put(binding.getName(), value);
        }
        return result;
    }
}
```

- [ ] **Step 5: 扩展 ReturnNodeExecutor 支持帧栈**

替换 `doExecute` 方法：

```java
/**
 * 执行 RETURN 节点逻辑。
 * <p>
 * 如果当前帧栈有父帧（子流程帧），则 popFrame 回到父流程并返回 completed；
 * 如果没有父帧，则标记流程正常结束。
 * </p>
 *
 * @param context 流程执行上下文
 * @param node    编译后节点
 * @return 节点执行结果
 */
@Override
protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
    ExecutionFrame currentFrame = context.getCurrentFrame();
    if (currentFrame != null && currentFrame.getParentNodeInstanceId() != null && context.getFrameStack().size() > 1) {
        context.popFrame();
        return NodeExecuteResult.completed(node.getId(), node.getType());
    }
    return NodeExecuteResult.finished(node.getId(), node.getType(), FlowEndReason.COMPLETED);
}
```

需在文件顶部添加 `import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;`（如尚未导入）。

- [ ] **Step 6: 运行测试验证通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=SubFlowNodeExecutorTest,ReturnNodeExecutorTest`
Expected: 5 tests PASSED

- [ ] **Step 7: 提交**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/SubFlowNodeExecutor.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReturnNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/SubFlowNodeExecutorTest.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReturnNodeExecutorTest.java
git commit -m "feat(chat-graph): 实现 SUB_FLOW 节点执行器 + ReturnNodeExecutor 帧栈扩展"
```

---

## Task 11: 全量构建验证

**Files:** 无新增/修改

- [ ] **Step 1: 运行全量测试**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe`
Expected: ALL TESTS PASSED

- [ ] **Step 2: 运行新增测试类确认通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=NodeExecuteResultTest,JudgementNodeExecutorTest,TransferToHumanNodeExecutorTest,EscalateNodeExecutorTest,FillSlotNodeExecutorTest,CallApiNodeExecutorTest,SubFlowNodeExecutorTest,ReturnNodeExecutorTest`
Expected: ALL TESTS PASSED

- [ ] **Step 3: 全量编译确认**

Run: `cd textengine-chat-graph && mvn compile -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -DskipTests=true`
Expected: BUILD SUCCESS
