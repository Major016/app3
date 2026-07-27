# Typed Flow Compile Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将多轮对话引擎编译产物从 `Object config` 和 `String condition` 改造为强类型节点配置与 Aviator 预编译条件表达式。

**Architecture:** `CanvasNodeJson.config` 仍作为原始 JSON 入参存在，但 `CanvasFlowCompiler` 在编译期按 `FlowNodeType` 显式解析为 `BaseNodeConfig` 子类，`CompiledNode` 不再保存 raw object。`CanvasFlowCompiler` 同时将条件边表达式编译成 `CompiledCondition`，`EdgeRouter` 运行期只注入 `vendorParam`、`slot`、`svc` 三个根变量并执行 Aviator 表达式。

**Tech Stack:** Java 17、Spring Boot、FastJSON 1.2.83、Aviator 5.4.3、JUnit 4、Mockito、Maven 数禾 profiles。

---

## Scope And Constraints

- 本计划只处理 `textengine-chat-graph` 模块内编译产物类型化、条件表达式编译和路由求值，不实现 `FillSlotNodeExecutor`、`JudgementNodeExecutor`、`CallApiNodeExecutor` 等业务桩逻辑。
- 不保留 `CompiledNode` 的 `Object config` 字段，不提供 `FlowNodeType.toConfig(Object rawConfig)`。
- `FlowNodeType` 可记录 `configClass` 对应关系，但配置解析必须留在 `CanvasFlowCompiler` 的显式分派方法中。
- `CanvasNodeJson.config` 可以继续是 `Object`，因为它是数据库 JSON 反序列化入口，不进入 `CompiledFlowDefinition`。
- `FlowNodeType.code` 必须直接与 PRD/YAML 节点标签对齐：`callApi`、`fillSlot`、`subFlow`、`transferToHuman`。不增加 `prdCode`，不保留 snake_case 兼容分支。
- Java 文件必须满足仓库 `AGENTS.md`：类、成员变量、方法补齐 Javadoc；JUnit 使用 JUnit 4；单行不超过 120 字符。
- 不自动 commit。若用户明确要求提交，再按仓库 Git 规范创建提交。

## File Structure

### New Production Files

- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/CompiledCondition.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/BaseNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/VariableDeclaration.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/VariableRef.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/ParamBindingMode.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/ParamBinding.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/ReplyType.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/ExceptionHandlingStrategy.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/StartNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/JudgementNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/ReplyNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/CallApiNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/FillSlotNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/SubFlowNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/ReturnNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/TransferToHumanNodeConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/EscalateNodeConfig.java`

### Modified Production Files

- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/FlowNodeType.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/CompiledNode.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/CompiledEdge.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompiler.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/expression/ConditionExpressionEvaluator.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/runtime/EdgeRouter.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/ReplyNodeExecutor.java`

### New Or Modified Test Files

- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/testsupport/FlowYamlTestUtils.java`
- Create: `textengine-chat-graph/src/test/resources/flows/vas-l2-refund.yaml`
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompilerTest.java`
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/expression/ConditionExpressionEvaluatorTest.java`
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/runtime/EdgeRouterTest.java`

## Shared Test Command

Run from `textengine-chat-graph` for task-level verification:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest,ConditionExpressionEvaluatorTest,EdgeRouterTest
```

Expected final result: `BUILD SUCCESS`，且三个测试类全部通过。

---

### Task 1: Add YAML Test Utils And Typed Config Model Tests

**Files:**
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/testsupport/FlowYamlTestUtils.java`
- Create: `textengine-chat-graph/src/test/resources/flows/vas-l2-refund.yaml`
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompilerTest.java`

- [ ] **Step 1: Create YAML resource for the valid refund flow**

Create `textengine-chat-graph/src/test/resources/flows/vas-l2-refund.yaml` with this content. Keep YAML tags such as `!<start>`、`!<subFlow>`、`!<condition>` intact because the test utility will normalize them before SnakeYAML parses the file.

```yaml
code: vasL2Refund
vendorParams:
- name: uid
  desc: 用户ID
- name: isLoggedIn
  desc: 是否已登录，1=是 0=否
- name: isSuspectedFraud
  desc: 是否疑似黑灰产，1=是 0=否
- name: rtUsrCjjRelatedVipRefundUserCnt
  desc: 关联退款用户数
- name: rtUsrUserLoanSuccessFlag
  desc: 是否授信未动支，1=是 0=否
nodes:
- !<start>
  code: start
  name: 起始
  edges:
  - !<direct>
    to: queryOrderSub

- !<subFlow>
  code: queryOrderSub
  name: 查询订单
  edges:
  - !<condition>
    to: checkSpecialProduct
    label: 订单选定完成
    expression: null
  subFlowCode: vasQueryOrder
  inputsMapping: []

- !<judgement>
  code: checkSpecialProduct
  name: 判断特殊产品引导
  edges:
  - !<condition>
    to: guideCombinedProduct
    label: 联运会员
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'VIPSHIP_COMBINED' || slot.vasQueryOrder.selectedOrder.productSubClass == 'COMBINED_FEE_REDUCTION_PACKAGE'
  - !<condition>
    to: guideLightAsset
    label: 轻资产权益卡
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'LIGHT_24_FEE_PACKAGE'
  - !<condition>
    to: checkOrderStatus
    label: 进入状态路由
    expression: null

- !<judgement>
  code: checkOrderStatus
  name: 判断订单状态
  edges:
  - !<condition>
    to: guideCancelOrder
    label: 待生效订单
    expression: slot.vasQueryOrder.selectedOrder.orderStatus == 'INIT'
  - !<condition>
    to: refundingEnd
    label: 退款中
    expression: slot.vasQueryOrder.selectedOrder.orderStatus == 'REFUNDING'
  - !<condition>
    to: refundedEnd
    label: 已全额退款
    expression: slot.vasQueryOrder.selectedOrder.orderStatus == 'REFUND_FULL'
  - !<condition>
    to: closedEnd
    label: 已关闭
    expression: slot.vasQueryOrder.selectedOrder.orderStatus == 'CLOSED' || slot.vasQueryOrder.selectedOrder.orderStatus == 'TERMINATED'
  - !<condition>
    to: routeOpenRefund
    label: 生效中
    expression: slot.vasQueryOrder.selectedOrder.orderStatus == 'OPEN'
  - !<condition>
    to: routeExpiredRefund
    label: 已过期
    expression: slot.vasQueryOrder.selectedOrder.orderStatus == 'EXPIRED'
  - !<condition>
    to: routePartialRefund
    label: 已部分退款
    expression: slot.vasQueryOrder.selectedOrder.orderStatus == 'REFUND_PARTIAL'
  - !<condition>
    to: unmatchedToHuman
    label: 未匹配状态
    expression: null

- !<judgement>
  code: routeOpenRefund
  name: 生效中退款路由
  edges:
  - !<condition>
    to: annualSavingOpenSub
    label: 年卡和省钱卡
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'GOLD_MEMBER' || slot.vasQueryOrder.selectedOrder.productSubClass == 'PLATINUM_MEMBER' || slot.vasQueryOrder.selectedOrder.productSubClass == 'SAVING_CARD'
  - !<condition>
    to: monthlyMemberOpenSub
    label: 月付会员
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'MONTHLY_MEMBER'
  - !<condition>
    to: boostCreditOpenSub
    label: 加速卡和提额卡
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'ACCELERATION_CARD' || slot.vasQueryOrder.selectedOrder.productSubClass != 'WITHDRAWAL_CARD'
  - !<condition>
    to: feePackageOpenSub
    label: 优享权益包
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'FEE_REDUCTION_PACKAGE'
  - !<condition>
    to: unmatchedToHuman
    label: 未匹配
    expression: null

- !<judgement>
  code: routeExpiredRefund
  name: 过期退款路由
  edges:
  - !<condition>
    to: annualInsureExpiredSub
    label: 年卡和权益小卡过期
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'GOLD_MEMBER' || slot.vasQueryOrder.selectedOrder.productSubClass == 'PLATINUM_MEMBER' || slot.vasQueryOrder.selectedOrder.productClass == 'INSURE'
  - !<condition>
    to: monthlyMemberExpiredSub
    label: 月付会员过期
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'MONTHLY_MEMBER'
  - !<condition>
    to: feePackageExpiredSub
    label: 优享权益包过期
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'FEE_REDUCTION_PACKAGE'
  - !<condition>
    to: unmatchedToHuman
    label: 未匹配
    expression: null

- !<judgement>
  code: routePartialRefund
  name: 补退差额路由
  edges:
  - !<condition>
    to: feePackagePartialSub
    label: 优享权益包补退
    expression: slot.vasQueryOrder.selectedOrder.productSubClass == 'FEE_REDUCTION_PACKAGE'
  - !<condition>
    to: memberInsurePartialSub
    label: 会员和权益小卡补退
    expression: slot.vasQueryOrder.selectedOrder.productClass == 'VIPSHIP' || slot.vasQueryOrder.selectedOrder.productClass == 'INSURE'
  - !<condition>
    to: unmatchedToHuman
    label: 未匹配
    expression: null

- !<reply>
  code: guideCombinedProduct
  name: 联运产品引导
  type: config
  edges: []
  reply: 您这笔订单属于联运产品，建议您通过对应联运渠道查看和处理；如仍需协助，可联系人工客服进一步确认。

- !<reply>
  code: guideLightAsset
  name: 轻资产权益卡引导
  type: config
  edges: []
  reply: 您这笔订单属于轻资产权益卡，当前请通过对应产品入口查看处理；如仍需协助，可联系人工客服进一步确认。

- !<reply>
  code: guideCancelOrder
  name: 取消订单引导
  type: config
  edges: []
  reply: 您这笔订单当前还未正式生效，如需取消，请在订单入口发起取消；如页面无法操作，可联系人工客服进一步处理。

- !<reply>
  code: refundingEnd
  name: 退款中
  type: config
  edges: []
  reply: 您的订单正在退款中，款项预计1-3个工作日到账，请您耐心等待并留意到账信息。

- !<reply>
  code: refundedEnd
  name: 已全额退款
  type: config
  edges: []
  reply: 您的订单已全额退款，无需再次申请。

- !<reply>
  code: closedEnd
  name: 已关闭不可退
  type: config
  edges: []
  reply: 您的订单已关闭，无法办理退款。

- !<transferToHuman>
  code: unmatchedToHuman
  name: 未匹配到退款路径
  edges: []
  reply: 操作未成功，将为您转接人工客服协助处理，请稍等。
  reason: 未匹配到退款路径
  params:
  - name: orderNo
    from: slot.vasQueryOrder.selectedOrder.orderNo
  - name: productClass
    from: slot.vasQueryOrder.selectedOrder.productClass
  - name: productSubClass
    from: slot.vasQueryOrder.selectedOrder.productSubClass

- !<subFlow>
  code: annualSavingOpenSub
  name: 年卡和省钱卡已开通退款
  edges: []
  subFlowCode: vasAnnualSavingCardRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder

- !<subFlow>
  code: boostCreditOpenSub
  name: 加速卡和提额卡已开通退款
  edges: []
  subFlowCode: vasBoostCreditCardRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder

- !<subFlow>
  code: monthlyMemberOpenSub
  name: 月付会员已开通退款
  edges: []
  subFlowCode: vasMonthlyMemberOpenRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder

- !<subFlow>
  code: feePackageOpenSub
  name: 优享权益包已开通退款
  edges: []
  subFlowCode: vasFeePackageOpenRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder

- !<subFlow>
  code: annualInsureExpiredSub
  name: 年卡和权益小卡过期退款
  edges: []
  subFlowCode: vasAnnualInsureExpiredRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder

- !<subFlow>
  code: monthlyMemberExpiredSub
  name: 月付会员过期退款
  edges: []
  subFlowCode: vasMonthlyMemberExpiredRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder

- !<subFlow>
  code: feePackageExpiredSub
  name: 优享权益包过期退款
  edges: []
  subFlowCode: vasFeePackageExpiredRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder

- !<subFlow>
  code: feePackagePartialSub
  name: 优享权益包补退差额
  edges: []
  subFlowCode: vasFeePackagePartialRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder

- !<subFlow>
  code: memberInsurePartialSub
  name: 会员和权益小卡补退差额
  edges: []
  subFlowCode: vasMemberInsurePartialRefund
  inputsMapping:
  - name: selectedOrder
    mode: ref
    from: slot.vasQueryOrder.selectedOrder
```

- [ ] **Step 2: Create FlowYamlTestUtils**

Create `FlowYamlTestUtils.java`:

```java
package cn.caijiajia.textengine.chat.graph.testsupport;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程 YAML 测试工具，用于把 PRD 风格 YAML 转换为编译器使用的 CanvasFlowJson。
 *
 * @author TextEngine
 * @since 1.0
 */
public final class FlowYamlTestUtils {

    /** 测试用二级退款流程 YAML 资源路径。 */
    private static final String VAS_L2_REFUND_RESOURCE = "/flows/vas-l2-refund.yaml";

    /**
     * 禁止实例化工具类。
     */
    private FlowYamlTestUtils() {
    }

    /**
     * 加载测试用二级退款流程 YAML 并转换为 CanvasFlowJson。
     *
     * @return 画布流程 JSON
     */
    public static CanvasFlowJson loadVasL2RefundCanvasFlowJson() {
        return yamlToCanvasFlowJson(loadResourceAsString(VAS_L2_REFUND_RESOURCE));
    }

    /**
     * 加载测试用二级退款流程 YAML 并转换为数据库 configContent JSON 字符串。
     *
     * @return 数据库 configContent JSON 字符串
     */
    public static String loadVasL2RefundConfigJson() {
        return yamlToConfigJson(loadResourceAsString(VAS_L2_REFUND_RESOURCE));
    }

    /**
     * 将 PRD 风格 YAML 转换为数据库 configContent JSON 字符串。
     *
     * @param yaml PRD 风格流程 YAML
     * @return 数据库 configContent JSON 字符串
     */
    public static String yamlToConfigJson(String yaml) {
        return JSON.toJSONString(yamlToCanvasFlowJson(yaml));
    }

    /**
     * 将 PRD 风格 YAML 转换为 CanvasFlowJson。
     *
     * @param yaml PRD 风格流程 YAML
     * @return 画布流程 JSON
     */
    public static CanvasFlowJson yamlToCanvasFlowJson(String yaml) {
        Map<String, Object> root = loadYamlAsMap(normalizeYamlTags(yaml));
        CanvasFlowJson canvasFlowJson = new CanvasFlowJson();
        canvasFlowJson.setSchemaVersion("test-yaml-v1");
        canvasFlowJson.setFlowCode(toStringValue(root.get("code")));
        canvasFlowJson.setFlowName(toStringValue(root.get("name")));

        List<CanvasNodeJson> nodes = new ArrayList<CanvasNodeJson>();
        List<CanvasEdgeJson> edges = new ArrayList<CanvasEdgeJson>();
        List<Map<String, Object>> yamlNodes = castMapList(root.get("nodes"));
        for (Map<String, Object> yamlNode : yamlNodes) {
            CanvasNodeJson node = toCanvasNode(yamlNode);
            nodes.add(node);
            if (FlowNodeType.START.equals(node.getType())) {
                canvasFlowJson.setStartNodeId(node.getId());
            }
            edges.addAll(toCanvasEdges(node.getId(), castMapList(yamlNode.get("edges"))));
        }
        canvasFlowJson.setNodes(nodes);
        canvasFlowJson.setEdges(edges);
        return canvasFlowJson;
    }

    /**
     * 将 YAML tag 行转换为普通 type 字段，便于 SnakeYAML 解析。
     *
     * @param yaml 原始 YAML
     * @return 去 tag 后的 YAML
     */
    private static String normalizeYamlTags(String yaml) {
        return yaml.replaceAll("(?m)^(\\s*)-\\s*!<([^>]+)>\\s*$", "$1- type: $2");
    }

    /**
     * 将 YAML 字符串解析为 Map。
     *
     * @param yaml YAML 字符串
     * @return YAML 根 Map
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> loadYamlAsMap(String yaml) {
        return new Yaml().loadAs(yaml, LinkedHashMap.class);
    }

    /**
     * 将 YAML 节点转换为 CanvasNodeJson。
     *
     * @param yamlNode YAML 节点 Map
     * @return 画布节点 JSON
     */
    private static CanvasNodeJson toCanvasNode(Map<String, Object> yamlNode) {
        CanvasNodeJson node = new CanvasNodeJson();
        node.setId(toStringValue(yamlNode.get("code")));
        node.setName(toStringValue(yamlNode.get("name")));
        node.setType(FlowNodeType.fromCode(toStringValue(yamlNode.get("type"))));
        node.setConfig(toNodeConfig(yamlNode));
        return node;
    }

    /**
     * 从 YAML 节点中抽取节点配置字段。
     *
     * @param yamlNode YAML 节点 Map
     * @return 节点配置 JSON 对象
     */
    private static JSONObject toNodeConfig(Map<String, Object> yamlNode) {
        JSONObject config = new JSONObject();
        for (Map.Entry<String, Object> entry : yamlNode.entrySet()) {
            String key = entry.getKey();
            if (!"type".equals(key) && !"code".equals(key) && !"name".equals(key) && !"edges".equals(key)) {
                config.put(key, entry.getValue());
            }
        }
        return config;
    }

    /**
     * 将 YAML 边列表转换为 CanvasEdgeJson 列表。
     *
     * @param sourceNodeId 来源节点 ID
     * @param yamlEdges YAML 边列表
     * @return 画布边 JSON 列表
     */
    private static List<CanvasEdgeJson> toCanvasEdges(String sourceNodeId, List<Map<String, Object>> yamlEdges) {
        List<CanvasEdgeJson> edges = new ArrayList<CanvasEdgeJson>();
        for (int index = 0; index < yamlEdges.size(); index++) {
            Map<String, Object> yamlEdge = yamlEdges.get(index);
            CanvasEdgeJson edge = new CanvasEdgeJson();
            edge.setId(sourceNodeId + "_" + toStringValue(yamlEdge.get("to")) + "_" + index);
            edge.setSource(sourceNodeId);
            edge.setTarget(toStringValue(yamlEdge.get("to")));
            edge.setType(FlowEdgeType.fromCode(toStringValue(yamlEdge.get("type"))));
            edge.setLabel(toStringValue(yamlEdge.get("label")));
            edge.setCondition(toStringValue(yamlEdge.get("expression")));
            edge.setUserSay(toStringValue(yamlEdge.get("userSay")));
            edges.add(edge);
        }
        return edges;
    }

    /**
     * 将对象安全转换为字符串。
     *
     * @param value 原始对象
     * @return 字符串值
     */
    private static String toStringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 将对象转换为 Map 列表。
     *
     * @param value 原始对象
     * @return Map 列表
     */
    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> castMapList(Object value) {
        if (value == null) {
            return new ArrayList<Map<String, Object>>();
        }
        return (List<Map<String, Object>>) value;
    }

    /**
     * 读取 classpath 资源为字符串。
     *
     * @param resourcePath classpath 资源路径
     * @return 资源文本
     */
    private static String loadResourceAsString(String resourcePath) {
        InputStream inputStream = FlowYamlTestUtils.class.getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new IllegalStateException("Test resource not found: " + resourcePath);
        }
        try {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read test resource: " + resourcePath, ex);
        }
    }
}
```

- [ ] **Step 3: Write failing YAML-based compiler test**

Add imports to `CanvasFlowCompilerTest.java`:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.TransferToHumanNodeConfig;
import cn.caijiajia.textengine.chat.graph.testsupport.FlowYamlTestUtils;
import com.alibaba.fastjson.JSON;

import java.util.List;
```

Add this test method:

```java
@Test
public void compileShouldConvertValidYamlToTypedFlowDefinition() {
    String configJson = FlowYamlTestUtils.loadVasL2RefundConfigJson();
    CanvasFlowJson flowJson = JSON.parseObject(configJson, CanvasFlowJson.class);

    CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

    Assert.assertEquals("vasL2Refund", definition.getFlowCode());
    Assert.assertEquals("start", definition.getStartNodeId());
    Assert.assertTrue(definition.getNode("queryOrderSub").getConfig() instanceof SubFlowNodeConfig);
    Assert.assertTrue(definition.getNode("guideCombinedProduct").getConfig() instanceof ReplyNodeConfig);
    Assert.assertTrue(definition.getNode("unmatchedToHuman").getConfig() instanceof TransferToHumanNodeConfig);

    SubFlowNodeConfig subFlowConfig = (SubFlowNodeConfig) definition.getNode("queryOrderSub").getConfig();
    Assert.assertEquals("vasQueryOrder", subFlowConfig.getSubFlowCode());
    Assert.assertEquals(0, subFlowConfig.getInputsMapping().size());

    ReplyNodeConfig replyConfig = (ReplyNodeConfig) definition.getNode("guideCombinedProduct").getConfig();
    Assert.assertEquals(ReplyType.CONFIG, replyConfig.getType());
    Assert.assertTrue(replyConfig.getReply().contains("联运产品"));

    TransferToHumanNodeConfig transferConfig = (TransferToHumanNodeConfig) definition
            .getNode("unmatchedToHuman").getConfig();
    Assert.assertEquals("未匹配到退款路径", transferConfig.getReason());
    Assert.assertEquals(3, transferConfig.getParams().size());

    List<CompiledEdge> checkSpecialProductEdges = definition.getOutgoingEdges("checkSpecialProduct");
    Assert.assertEquals(3, checkSpecialProductEdges.size());
    Assert.assertFalse(checkSpecialProductEdges.get(0).getCondition().isDefaultCondition());
    Assert.assertNotNull(checkSpecialProductEdges.get(0).getCondition().getCompiledExpression());
    Assert.assertTrue(checkSpecialProductEdges.get(2).getCondition().isDefaultCondition());
}
```

- [ ] **Step 4: Run YAML-based compiler test to verify it fails**

Run from `textengine-chat-graph`:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest#compileShouldConvertValidYamlToTypedFlowDefinition
```

Expected: FAIL because `FlowNodeType` still uses snake_case code and `CompiledNode.getConfig()` still returns raw object.

- [ ] **Step 5: Write focused failing tests for typed node config and condition compile**

Add imports to `CanvasFlowCompilerTest.java`:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.FillSlotNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyType;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
```

Add these test methods:

```java
@Test
public void compileShouldConvertReplyConfigToTypedConfig() {
    CanvasFlowJson flowJson = baseFlowJson();
    CanvasNodeJson reply = node("reply", FlowNodeType.REPLY);
    JSONObject config = new JSONObject();
    config.put("type", "config");
    config.put("reply", "已收到您的问题");
    config.put("maxStayCount", 2);
    reply.setConfig(config);
    flowJson.setNodes(Arrays.asList(node("start", FlowNodeType.START), reply));
    flowJson.setEdges(Collections.singletonList(edge("e1", "start", "reply", FlowEdgeType.DIRECT)));

    CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

    Assert.assertTrue(definition.getNode("reply").getConfig() instanceof ReplyNodeConfig);
    ReplyNodeConfig replyConfig = (ReplyNodeConfig) definition.getNode("reply").getConfig();
    Assert.assertEquals(ReplyType.CONFIG, replyConfig.getType());
    Assert.assertEquals("已收到您的问题", replyConfig.getReply());
    Assert.assertEquals(Integer.valueOf(2), replyConfig.getMaxStayCount());
}

@Test
public void compileShouldConvertCallApiConfigToTypedConfig() {
    CanvasFlowJson flowJson = baseFlowJson();
    CanvasNodeJson callApi = node("callApi", FlowNodeType.CALL_API);
    JSONObject config = new JSONObject();
    config.put("service", "orderQueryService");
    config.put("exceptionHandling", "transferToHuman");
    config.put("exceptionReply", "查询失败，已为您转人工");
    config.put("collectPrompt", "请提供订单号");
    config.put("maxStayCount", 3);
    JSONObject param = new JSONObject();
    param.put("param", "orderNo");
    param.put("mode", "ref");
    param.put("from", "slot.orderNo");
    config.put("params", Collections.singletonList(param));
    callApi.setConfig(config);
    flowJson.setNodes(Arrays.asList(node("start", FlowNodeType.START), callApi));
    flowJson.setEdges(Collections.singletonList(edge("e1", "start", "callApi", FlowEdgeType.DIRECT)));

    CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

    Assert.assertTrue(definition.getNode("callApi").getConfig() instanceof CallApiNodeConfig);
    CallApiNodeConfig apiConfig = (CallApiNodeConfig) definition.getNode("callApi").getConfig();
    Assert.assertEquals("orderQueryService", apiConfig.getService());
    Assert.assertEquals("查询失败，已为您转人工", apiConfig.getExceptionReply());
    Assert.assertEquals(1, apiConfig.getParams().size());
    ParamBinding binding = apiConfig.getParams().get(0);
    Assert.assertEquals("orderNo", binding.getParam());
    Assert.assertEquals(ParamBindingMode.REF, binding.getMode());
    Assert.assertEquals("slot.orderNo", binding.getFrom());
}

@Test
public void compileShouldConvertFillSlotConfigToTypedConfig() {
    CanvasFlowJson flowJson = baseFlowJson();
    CanvasNodeJson fillSlot = node("fillSlot", FlowNodeType.FILL_SLOT);
    JSONObject slot = new JSONObject();
    slot.put("name", "city");
    slot.put("desc", "城市名称");
    slot.put("type", "string");
    JSONObject config = new JSONObject();
    config.put("slots", Collections.singletonList(slot));
    config.put("collectPrompt", "请问您所在城市是哪里");
    config.put("maxStayCount", 2);
    fillSlot.setConfig(config);
    flowJson.setNodes(Arrays.asList(node("start", FlowNodeType.START), fillSlot));
    flowJson.setEdges(Collections.singletonList(edge("e1", "start", "fillSlot", FlowEdgeType.DIRECT)));

    CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

    Assert.assertTrue(definition.getNode("fillSlot").getConfig() instanceof FillSlotNodeConfig);
    FillSlotNodeConfig slotConfig = (FillSlotNodeConfig) definition.getNode("fillSlot").getConfig();
    Assert.assertEquals("请问您所在城市是哪里", slotConfig.getCollectPrompt());
    Assert.assertEquals(1, slotConfig.getSlots().size());
    Assert.assertEquals("city", slotConfig.getSlots().get(0).getName());
}

@Test
public void compileShouldCompileConditionEdge() {
    CanvasFlowJson flowJson = baseFlowJson();
    flowJson.setNodes(Arrays.asList(
            node("start", FlowNodeType.START),
            node("judge", FlowNodeType.JUDGEMENT),
            node("reply", FlowNodeType.REPLY)
    ));
    CanvasEdgeJson direct = edge("e1", "start", "judge", FlowEdgeType.DIRECT);
    CanvasEdgeJson condition = edge("e2", "judge", "reply", FlowEdgeType.CONDITION);
    condition.setCondition("slot.age >= 18");
    flowJson.setEdges(Arrays.asList(direct, condition));

    CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

    CompiledCondition compiledCondition = definition.getOutgoingEdges("judge").get(0).getCondition();

    Assert.assertNotNull(compiledCondition);
    Assert.assertFalse(compiledCondition.isDefaultCondition());
    Assert.assertEquals("slot.age >= 18", compiledCondition.getExpression());
    Assert.assertNotNull(compiledCondition.getCompiledExpression());
}

@Test(expected = IllegalArgumentException.class)
public void compileShouldRejectInvalidConditionExpression() {
    CanvasFlowJson flowJson = baseFlowJson();
    flowJson.setNodes(Arrays.asList(
            node("start", FlowNodeType.START),
            node("judge", FlowNodeType.JUDGEMENT),
            node("reply", FlowNodeType.REPLY)
    ));
    CanvasEdgeJson direct = edge("e1", "start", "judge", FlowEdgeType.DIRECT);
    CanvasEdgeJson condition = edge("e2", "judge", "reply", FlowEdgeType.CONDITION);
    condition.setCondition("slot.age >=");
    flowJson.setEdges(Arrays.asList(direct, condition));

    compiler.compile(1L, flowJson);
}
```

If helper methods do not exist, add them to the same test class:

```java
private CanvasFlowJson baseFlowJson() {
    CanvasFlowJson flowJson = new CanvasFlowJson();
    flowJson.setFlowCode("testFlow");
    flowJson.setFlowName("测试流程");
    flowJson.setStartNodeId("start");
    return flowJson;
}

private CanvasNodeJson node(String id, FlowNodeType type) {
    CanvasNodeJson node = new CanvasNodeJson();
    node.setId(id);
    node.setType(type);
    node.setName(id);
    return node;
}

private CanvasEdgeJson edge(String id, String source, String target, FlowEdgeType type) {
    CanvasEdgeJson edge = new CanvasEdgeJson();
    edge.setId(id);
    edge.setSource(source);
    edge.setTarget(target);
    edge.setType(type);
    return edge;
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run from `textengine-chat-graph`:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest
```

Expected: FAIL because `ReplyNodeConfig`、`CallApiNodeConfig`、`FillSlotNodeConfig`、`CompiledCondition` do not exist or `CompiledNode.getConfig()` still returns raw object.

---

### Task 2: Add Typed Config Domain Classes

**Files:**
- Create: all files under `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/`

- [ ] **Step 1: Create base config and shared value objects**

Create `BaseNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import java.io.Serializable;

/**
 * 节点编译后配置的基础类型，用于约束编译产物不再携带原始 JSON 对象。
 *
 * @author TextEngine
 * @since 1.0
 */
public abstract class BaseNodeConfig implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;
}
```

Create `VariableDeclaration.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 变量声明，用于 start 入参与 fillSlot 槽位定义。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
public class VariableDeclaration implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;

    /** 变量名称。 */
    private String name;

    /** 变量说明。 */
    private String desc;

    /** 变量类型。 */
    private String type;
}
```

Create `VariableRef.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 变量引用位置，用于 return 节点输出来源。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
public class VariableRef implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;

    /** 根变量来源，取值为 slot 或 svc。 */
    private String source;

    /** 根变量下的路径。 */
    private String path;
}
```

Create `ParamBindingMode.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.alibaba.fastjson.annotation.JSONField;

/**
 * 参数绑定模式。
 *
 * @author TextEngine
 * @since 1.0
 */
public enum ParamBindingMode {

    /** 引用已有变量。 */
    REF("ref"),

    /** 运行期采集用户输入。 */
    COLLECT("collect"),

    /** 字面量值。 */
    LITERAL("literal");

    /** JSON 编码。 */
    private final String code;

    /**
     * 创建参数绑定模式。
     *
     * @param code JSON 编码
     */
    ParamBindingMode(String code) {
        this.code = code;
    }

    /**
     * 获取 JSON 编码。
     *
     * @return JSON 编码
     */
    @JSONField
    public String getCode() {
        return code;
    }

    /**
     * 根据 JSON 编码解析绑定模式。
     *
     * @param code JSON 编码
     * @return 参数绑定模式
     */
    @JSONCreator
    public static ParamBindingMode fromCode(String code) {
        for (ParamBindingMode mode : values()) {
            if (mode.code.equals(code)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unknown param binding mode: " + code);
    }
}
```

Create `ParamBinding.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 参数绑定配置，用于 callApi 入参与 subFlow 入参映射。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
public class ParamBinding implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;

    /** 目标参数名。 */
    private String param;

    /** 子流程入参名。 */
    private String name;

    /** 参数绑定模式。 */
    private ParamBindingMode mode;

    /** 引用来源路径。 */
    private String from;

    /** 字面量值。 */
    private Object value;
}
```

Create `ReplyType.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.alibaba.fastjson.annotation.JSONField;

/**
 * 回复节点生成回复内容的方式。
 *
 * @author TextEngine
 * @since 1.0
 */
public enum ReplyType {

    /** 固定配置回复。 */
    CONFIG("config"),

    /** LLM 生成回复。 */
    LLM("llm");

    /** JSON 编码。 */
    private final String code;

    /**
     * 创建回复类型。
     *
     * @param code JSON 编码
     */
    ReplyType(String code) {
        this.code = code;
    }

    /**
     * 获取 JSON 编码。
     *
     * @return JSON 编码
     */
    @JSONField
    public String getCode() {
        return code;
    }

    /**
     * 根据 JSON 编码解析回复类型。
     *
     * @param code JSON 编码
     * @return 回复类型
     */
    @JSONCreator
    public static ReplyType fromCode(String code) {
        for (ReplyType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown reply type: " + code);
    }
}
```

Create `ExceptionHandlingStrategy.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.alibaba.fastjson.annotation.JSONField;

/**
 * 外部服务异常处理策略。
 *
 * @author TextEngine
 * @since 1.0
 */
public enum ExceptionHandlingStrategy {

    /** 转人工处理。 */
    TRANSFER_TO_HUMAN("transferToHuman"),

    /** 退出当前流程。 */
    EXIT_FLOW("exitFlow");

    /** JSON 编码。 */
    private final String code;

    /**
     * 创建异常处理策略。
     *
     * @param code JSON 编码
     */
    ExceptionHandlingStrategy(String code) {
        this.code = code;
    }

    /**
     * 获取 JSON 编码。
     *
     * @return JSON 编码
     */
    @JSONField
    public String getCode() {
        return code;
    }

    /**
     * 根据 JSON 编码解析异常处理策略。
     *
     * @param code JSON 编码
     * @return 异常处理策略
     */
    @JSONCreator
    public static ExceptionHandlingStrategy fromCode(String code) {
        for (ExceptionHandlingStrategy strategy : values()) {
            if (strategy.code.equals(code)) {
                return strategy;
            }
        }
        throw new IllegalArgumentException("Unknown exception handling strategy: " + code);
    }
}
```

- [ ] **Step 2: Create node config classes**

Create `StartNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 开始节点配置，声明流程入参。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StartNodeConfig extends BaseNodeConfig {

    /** 流程入参声明列表。 */
    private List<VariableDeclaration> inputs;
}
```

Create `JudgementNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

/**
 * 判断节点配置，判断逻辑由出边条件表达式承载。
 *
 * @author TextEngine
 * @since 1.0
 */
public class JudgementNodeConfig extends BaseNodeConfig {
}
```

Create `ReplyNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 回复节点配置，支持固定回复和 LLM prompt 回复。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReplyNodeConfig extends BaseNodeConfig {

    /** 回复类型。 */
    private ReplyType type;
    /** 固定回复内容。 */
    private String reply;
    /** LLM prompt 内容。 */
    private String prompt;
    /** 最大停留次数。 */
    private Integer maxStayCount;
}
```

Create `CallApiNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 调用外部服务节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CallApiNodeConfig extends BaseNodeConfig {

    /** 服务标识。 */
    private String service;
    /** 异常处理策略。 */
    private ExceptionHandlingStrategy exceptionHandling;
    /** 异常回复内容。 */
    private String exceptionReply;
    /** 服务调用参数列表。 */
    private List<ParamBinding> params;
    /** 缺少参数时的采集提示。 */
    private String collectPrompt;
    /** 最大停留次数。 */
    private Integer maxStayCount;
}
```

Create `FillSlotNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 槽位采集节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FillSlotNodeConfig extends BaseNodeConfig {

    /** 槽位声明列表。 */
    private List<VariableDeclaration> slots;
    /** 采集提示语。 */
    private String collectPrompt;
    /** 最大停留次数。 */
    private Integer maxStayCount;
}
```

Create `SubFlowNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 子流程调用节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SubFlowNodeConfig extends BaseNodeConfig {

    /** 子流程编码。 */
    private String subFlowCode;
    /** 子流程入参映射列表。 */
    private List<ParamBinding> inputsMapping;
}
```

Create `ReturnNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 返回节点配置，用于子流程输出变量。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReturnNodeConfig extends BaseNodeConfig {

    /** 输出变量列表。 */
    private List<OutputMapping> outputs;

    /**
     * 输出变量映射。
     *
     * @author TextEngine
     * @since 1.0
     */
    @Data
    public static class OutputMapping {

        /** 输出变量名称。 */
        private String name;
        /** 输出变量来源。 */
        private VariableRef from;
    }
}
```

Create `TransferToHumanNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 转人工节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TransferToHumanNodeConfig extends BaseNodeConfig {

    /** 转人工前回复内容。 */
    private String reply;
    /** 转人工原因。 */
    private String reason;
    /** 转人工携带参数。 */
    private List<HumanParam> params;

    /**
     * 转人工参数映射。
     *
     * @author TextEngine
     * @since 1.0
     */
    @Data
    public static class HumanParam {

        /** 参数名称。 */
        private String name;
        /** 参数来源路径。 */
        private String from;
    }
}
```

Create `EscalateNodeConfig.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 升级到目标流程节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EscalateNodeConfig extends BaseNodeConfig {

    /** 升级前回复内容。 */
    private String reply;
    /** 目标流程编码。 */
    private String targetFlow;
    /** 升级原因。 */
    private String reason;
    /** 升级携带参数。 */
    private List<TransferToHumanNodeConfig.HumanParam> params;
}
```

- [ ] **Step 3: Run compile test and confirm remaining failures move forward**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest
```

Expected: FAIL because `CompiledNode` still uses `Object config` and `CanvasFlowCompiler` does not parse these classes.

---

### Task 3: Convert CompiledNode To BaseNodeConfig

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/CompiledNode.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/FlowNodeType.java`

- [ ] **Step 1: Modify FlowNodeType to record config class and use PRD code**

Update enum constants and fields to this shape while preserving existing package and imports:

```java
START("start", StartNodeConfig.class),
REPLY("reply", ReplyNodeConfig.class),
RETURN("return", ReturnNodeConfig.class),
JUDGEMENT("judgement", JudgementNodeConfig.class),
CALL_API("callApi", CallApiNodeConfig.class),
FILL_SLOT("fillSlot", FillSlotNodeConfig.class),
SUB_FLOW("subFlow", SubFlowNodeConfig.class),
TRANSFER_TO_HUMAN("transferToHuman", TransferToHumanNodeConfig.class),
ESCALATE("escalate", EscalateNodeConfig.class);

/** 节点类型编码。 */
private final String code;

/** 节点配置类型。 */
private final Class<? extends BaseNodeConfig> configClass;
```

Update constructor and methods:

```java
FlowNodeType(String code, Class<? extends BaseNodeConfig> configClass) {
    this.code = code;
    this.configClass = configClass;
}

/**
 * 获取节点类型编码。
 *
 * @return 节点类型编码
 */
public String getCode() {
    return code;
}

/**
 * 获取节点配置类型。
 *
 * @return 节点配置类型
 */
public Class<? extends BaseNodeConfig> getConfigClass() {
    return configClass;
}

/**
 * 根据编码解析节点类型。
 *
 * @param code 节点类型编码
 * @return 节点类型
 */
public static FlowNodeType fromCode(String code) {
    for (FlowNodeType type : values()) {
        if (type.code.equals(code)) {
            return type;
        }
    }
    throw new IllegalArgumentException("Unknown flow node type: " + code);
}
```

Add imports:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.EscalateNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.FillSlotNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.JudgementNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReturnNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.StartNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.TransferToHumanNodeConfig;
```

- [ ] **Step 2: Modify CompiledNode config type**

Replace `private Object config;` with:

```java
/** 节点强类型配置。 */
private BaseNodeConfig config;
```

Add import:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.BaseNodeConfig;
```

Add this method if the class does not already have an equivalent helper:

```java
/**
 * 按预期类型获取节点配置。
 *
 * @param configType 期望配置类型
 * @param <T> 配置泛型类型
 * @return 节点配置
 * @throws IllegalStateException 当实际配置类型不匹配时抛出
 */
public <T extends BaseNodeConfig> T getConfigAs(Class<T> configType) {
    if (!configType.isInstance(config)) {
        throw new IllegalStateException("Node config type mismatch, nodeId=" + id
                + ", expected=" + configType.getName()
                + ", actual=" + (config == null ? "null" : config.getClass().getName()));
    }
    return configType.cast(config);
}
```

- [ ] **Step 3: Run compile test and confirm compiler failures remain**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest
```

Expected: FAIL because `CanvasFlowCompiler.compileNode` still passes raw `Object` to `CompiledNode.setConfig(BaseNodeConfig)`.

---

### Task 4: Parse Node Config In CanvasFlowCompiler

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompiler.java`

- [ ] **Step 1: Add explicit config parsing dispatch**

Add imports:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.EscalateNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.FillSlotNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.JudgementNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReturnNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.StartNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.TransferToHumanNodeConfig;
import com.alibaba.fastjson.JSON;
```

Replace the line that sets raw config in `compileNode`:

```java
compiledNode.setConfig(nodeJson.getConfig());
```

with:

```java
compiledNode.setConfig(compileNodeConfig(nodeJson));
```

Add these methods to `CanvasFlowCompiler`:

```java
/**
 * 编译节点配置为强类型对象。
 *
 * @param nodeJson 画布节点 JSON
 * @return 强类型节点配置
 */
private BaseNodeConfig compileNodeConfig(CanvasNodeJson nodeJson) {
    switch (nodeJson.getType()) {
        case START:
            return parseConfig(nodeJson, StartNodeConfig.class);
        case REPLY:
            return parseConfig(nodeJson, ReplyNodeConfig.class);
        case RETURN:
            return parseConfig(nodeJson, ReturnNodeConfig.class);
        case JUDGEMENT:
            return parseConfig(nodeJson, JudgementNodeConfig.class);
        case CALL_API:
            return parseConfig(nodeJson, CallApiNodeConfig.class);
        case FILL_SLOT:
            return parseConfig(nodeJson, FillSlotNodeConfig.class);
        case SUB_FLOW:
            return parseConfig(nodeJson, SubFlowNodeConfig.class);
        case TRANSFER_TO_HUMAN:
            return parseConfig(nodeJson, TransferToHumanNodeConfig.class);
        case ESCALATE:
            return parseConfig(nodeJson, EscalateNodeConfig.class);
        default:
            throw new IllegalArgumentException("Unsupported node type: " + nodeJson.getType());
    }
}

/**
 * 将原始节点配置解析为指定类型。
 *
 * @param nodeJson 画布节点 JSON
 * @param configType 配置类型
 * @param <T> 配置泛型类型
 * @return 解析后的配置对象
 */
private <T extends BaseNodeConfig> T parseConfig(CanvasNodeJson nodeJson, Class<T> configType) {
    Object rawConfig = nodeJson.getConfig();
    if (rawConfig == null) {
        return JSON.parseObject("{}", configType);
    }
    try {
        return JSON.parseObject(JSON.toJSONString(rawConfig), configType);
    } catch (RuntimeException ex) {
        throw new IllegalArgumentException("Invalid node config, nodeId=" + nodeJson.getId()
                + ", nodeType=" + nodeJson.getType(), ex);
    }
}
```

- [ ] **Step 2: Run compiler tests**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest
```

Expected: typed config tests PASS; condition compile tests still FAIL because `CompiledCondition` and Aviator compile are not added.

---

### Task 5: Add CompiledCondition And Aviator Evaluator

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/CompiledCondition.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/expression/ConditionExpressionEvaluator.java`
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/expression/ConditionExpressionEvaluatorTest.java`

- [ ] **Step 1: Write evaluator tests**

Create `ConditionExpressionEvaluatorTest.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.expression;

import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.runtime.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.runtime.VariableContext;
import org.junit.Assert;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 条件表达式求值器测试。
 *
 * @author TextEngine
 * @since 1.0
 */
public class ConditionExpressionEvaluatorTest {

    /** 条件表达式求值器。 */
    private final ConditionExpressionEvaluator evaluator = new ConditionExpressionEvaluator();

    /**
     * 验证 Aviator 表达式可以读取 slot 根变量。
     */
    @Test
    public void evaluateShouldReadSlotVariables() {
        CompiledCondition condition = evaluator.compileCondition("slot.age >= 18");
        VariableContext context = variableContext(Collections.singletonMap("age", 20),
                Collections.<String, Object>emptyMap(), Collections.<String, Object>emptyMap());

        Assert.assertTrue(evaluator.evaluate(condition, context));
    }

    /**
     * 验证 Aviator 表达式可以读取 vendorParam 和 svc 根变量。
     */
    @Test
    public void evaluateShouldReadVendorParamAndSvcVariables() {
        CompiledCondition condition = evaluator.compileCondition(
                "vendorParam.channel == 'app' && svc.order.status == 'PAID'");
        Map<String, Object> vendorParam = Collections.<String, Object>singletonMap("channel", "app");
        Map<String, Object> order = Collections.<String, Object>singletonMap("status", "PAID");
        Map<String, Object> svc = Collections.<String, Object>singletonMap("order", order);
        VariableContext context = variableContext(Collections.<String, Object>emptyMap(), svc, vendorParam);

        Assert.assertTrue(evaluator.evaluate(condition, context));
    }

    /**
     * 验证空表达式被识别为默认条件。
     */
    @Test
    public void compileConditionShouldTreatBlankExpressionAsDefault() {
        CompiledCondition condition = evaluator.compileCondition(" ");

        Assert.assertTrue(condition.isDefaultCondition());
        Assert.assertNull(condition.getCompiledExpression());
    }

    /**
     * 构造变量上下文。
     *
     * @param slot 槽位变量
     * @param svc 服务变量
     * @param vendorParam 厂商入参
     * @return 变量上下文
     */
    private VariableContext variableContext(Map<String, Object> slot, Map<String, Object> svc,
                                            Map<String, Object> vendorParam) {
        ExecutionFrame frame = new ExecutionFrame();
        frame.setSlotVariables(new HashMap<String, Object>(slot));
        frame.setSvcVariables(new HashMap<String, Object>(svc));
        frame.setVendorParams(new HashMap<String, Object>(vendorParam));
        return new VariableContext(Collections.singletonList(frame));
    }
}
```

- [ ] **Step 2: Run evaluator tests to verify they fail**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ConditionExpressionEvaluatorTest
```

Expected: FAIL because `CompiledCondition` does not exist and `ConditionExpressionEvaluator` is still a stub.

- [ ] **Step 3: Add CompiledCondition class**

Create `CompiledCondition.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.compile.domain;

import com.googlecode.aviator.Expression;
import lombok.Data;

import java.io.Serializable;

/**
 * 编译后的条件表达式，避免运行期重复解析 Aviator 表达式。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
public class CompiledCondition implements Serializable {

    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;

    /** 原始条件表达式。 */
    private String expression;
    /** 是否默认条件分支。 */
    private boolean defaultCondition;
    /** Aviator 编译结果。 */
    private transient Expression compiledExpression;
}
```

- [ ] **Step 4: Implement ConditionExpressionEvaluator**

Replace stub methods with:

```java
/** 根变量 vendorParam。 */
private static final String VENDOR_PARAM_KEY = "vendorParam";

/** 根变量 slot。 */
private static final String SLOT_KEY = "slot";

/** 根变量 svc。 */
private static final String SVC_KEY = "svc";

/**
 * 编译条件表达式。
 *
 * @param expression 条件表达式
 * @return 编译后的条件表达式
 */
public CompiledCondition compileCondition(String expression) {
    CompiledCondition condition = new CompiledCondition();
    condition.setExpression(expression);
    if (expression == null || expression.trim().isEmpty()) {
        condition.setDefaultCondition(true);
        return condition;
    }
    condition.setCompiledExpression(AviatorEvaluator.compile(expression, true));
    return condition;
}

/**
 * 执行条件表达式。
 *
 * @param condition 编译后的条件表达式
 * @param variableContext 变量上下文
 * @return 条件是否命中
 */
public boolean evaluate(CompiledCondition condition, VariableContext variableContext) {
    if (condition == null) {
        return false;
    }
    if (condition.isDefaultCondition()) {
        return true;
    }
    Object result = condition.getCompiledExpression().execute(buildEnv(variableContext));
    if (!(result instanceof Boolean)) {
        throw new IllegalArgumentException("Condition expression must return boolean: " + condition.getExpression());
    }
    return (Boolean) result;
}

/**
 * 构造 Aviator 表达式执行环境。
 *
 * @param variableContext 变量上下文
 * @return Aviator 执行环境
 */
private Map<String, Object> buildEnv(VariableContext variableContext) {
    Map<String, Object> env = new HashMap<String, Object>();
    env.put(VENDOR_PARAM_KEY, variableContext.getVendorParams());
    env.put(SLOT_KEY, variableContext.getSlotVariables());
    env.put(SVC_KEY, variableContext.getSvcVariables());
    return env;
}
```

Add imports:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import com.googlecode.aviator.AviatorEvaluator;

import java.util.HashMap;
import java.util.Map;
```

If existing callers still use `evaluate(String, VariableContext)` or `compile(String)`, keep adapter methods without reintroducing string-only compiled edges:

```java
/**
 * 编译条件表达式，保留给过渡调用方使用。
 *
 * @param expression 条件表达式
 * @return Aviator 编译表达式
 */
public Expression compile(String expression) {
    return compileCondition(expression).getCompiledExpression();
}

/**
 * 执行原始条件表达式，保留给过渡调用方使用。
 *
 * @param expression 条件表达式
 * @param variableContext 变量上下文
 * @return 条件是否命中
 */
public boolean evaluate(String expression, VariableContext variableContext) {
    return evaluate(compileCondition(expression), variableContext);
}
```

- [ ] **Step 5: Run evaluator tests**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ConditionExpressionEvaluatorTest
```

Expected: PASS.

---

### Task 6: Compile Edge Conditions

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/CompiledEdge.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompiler.java`

- [ ] **Step 1: Change CompiledEdge condition field**

Replace:

```java
private String condition;
```

with:

```java
/** 编译后的条件表达式。 */
private CompiledCondition condition;
```

Add import:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
```

- [ ] **Step 2: Compile condition in CanvasFlowCompiler**

Add field to `CanvasFlowCompiler`:

```java
/** 条件表达式求值器。 */
private final ConditionExpressionEvaluator conditionExpressionEvaluator = new ConditionExpressionEvaluator();
```

Add import:

```java
import cn.caijiajia.textengine.chat.graph.engine.expression.ConditionExpressionEvaluator;
```

Replace edge condition assignment:

```java
compiledEdge.setCondition(edgeJson.getCondition());
```

with:

```java
if (FlowEdgeType.CONDITION.equals(edgeJson.getType())) {
    compiledEdge.setCondition(conditionExpressionEvaluator.compileCondition(edgeJson.getCondition()));
}
```

Wrap compile failures with edge context:

```java
try {
    if (FlowEdgeType.CONDITION.equals(edgeJson.getType())) {
        compiledEdge.setCondition(conditionExpressionEvaluator.compileCondition(edgeJson.getCondition()));
    }
} catch (RuntimeException ex) {
    throw new IllegalArgumentException("Invalid edge condition, edgeId=" + edgeJson.getId(), ex);
}
```

- [ ] **Step 3: Run compiler tests**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest,ConditionExpressionEvaluatorTest
```

Expected: PASS for typed config tests, condition compile test, invalid condition rejection test, and evaluator tests.

---

### Task 7: Route By Direct UserSay Condition And Default

**Files:**
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/runtime/EdgeRouterTest.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/runtime/EdgeRouter.java`

- [ ] **Step 1: Add failing EdgeRouter tests for condition and default condition**

Add imports:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.expression.ConditionExpressionEvaluator;
```

Add tests:

```java
@Test
public void routeShouldUseFirstMatchedConditionEdge() {
    CompiledEdge adult = edge("e1", "judge", "adult", FlowEdgeType.CONDITION);
    adult.setCondition(new ConditionExpressionEvaluator().compileCondition("slot.age >= 18"));
    CompiledEdge minor = edge("e2", "judge", "minor", FlowEdgeType.CONDITION);
    minor.setCondition(new ConditionExpressionEvaluator().compileCondition("slot.age < 18"));
    CompiledFlowDefinition definition = definitionWithEdges(adult, minor);
    FlowExecutionContext context = contextAt("judge", FlowNodeType.JUDGEMENT);
    context.getVariableContext().setSlotVariable("age", 20);

    router.route(definition, context, null);

    Assert.assertEquals("adult", context.getCurrentNodeCode());
}

@Test
public void routeShouldUseDefaultConditionWhenNoConditionMatched() {
    CompiledEdge adult = edge("e1", "judge", "adult", FlowEdgeType.CONDITION);
    adult.setCondition(new ConditionExpressionEvaluator().compileCondition("slot.age >= 18"));
    CompiledEdge defaultEdge = edge("e2", "judge", "unknown", FlowEdgeType.CONDITION);
    defaultEdge.setCondition(new ConditionExpressionEvaluator().compileCondition(null));
    CompiledFlowDefinition definition = definitionWithEdges(adult, defaultEdge);
    FlowExecutionContext context = contextAt("judge", FlowNodeType.JUDGEMENT);
    context.getVariableContext().setSlotVariable("age", 16);

    router.route(definition, context, null);

    Assert.assertEquals("unknown", context.getCurrentNodeCode());
}
```

Fix `definitionWithEdges` helper so multiple edges from the same source are preserved:

```java
private CompiledFlowDefinition definitionWithEdges(CompiledEdge... edges) {
    CompiledFlowDefinition definition = new CompiledFlowDefinition();
    Map<String, List<CompiledEdge>> outgoingEdgeIndex = new HashMap<String, List<CompiledEdge>>();
    for (CompiledEdge edge : edges) {
        List<CompiledEdge> sourceEdges = outgoingEdgeIndex.get(edge.getSource());
        if (sourceEdges == null) {
            sourceEdges = new ArrayList<CompiledEdge>();
            outgoingEdgeIndex.put(edge.getSource(), sourceEdges);
        }
        sourceEdges.add(edge);
    }
    definition.setOutgoingEdgeIndex(outgoingEdgeIndex);
    return definition;
}
```

If missing, add imports:

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
```

- [ ] **Step 2: Run router tests to verify they fail**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=EdgeRouterTest
```

Expected: FAIL because `EdgeRouter` does not evaluate `CONDITION` edges.

- [ ] **Step 3: Implement routing order**

Add field:

```java
/** 条件表达式求值器。 */
private final ConditionExpressionEvaluator conditionExpressionEvaluator = new ConditionExpressionEvaluator();
```

Add import:

```java
import cn.caijiajia.textengine.chat.graph.engine.expression.ConditionExpressionEvaluator;
```

Replace routing selection logic with methods matching this behavior:

```java
/**
 * 选择下一条边。
 *
 * @param edges 当前节点出边列表
 * @param context 流程执行上下文
 * @param edgeLabel 节点执行结果标签
 * @return 命中的边
 */
private CompiledEdge selectEdge(List<CompiledEdge> edges, FlowExecutionContext context, String edgeLabel) {
    CompiledEdge directEdge = selectDirectEdge(edges, edgeLabel);
    if (directEdge != null) {
        return directEdge;
    }
    CompiledEdge userSayEdge = selectUserSayEdge(edges, edgeLabel);
    if (userSayEdge != null) {
        return userSayEdge;
    }
    CompiledEdge conditionEdge = selectConditionEdge(edges, context);
    if (conditionEdge != null) {
        return conditionEdge;
    }
    return selectDefaultEdge(edges);
}

/**
 * 选择 direct 边。
 *
 * @param edges 当前节点出边列表
 * @param edgeLabel 节点执行结果标签
 * @return 命中的 direct 边
 */
private CompiledEdge selectDirectEdge(List<CompiledEdge> edges, String edgeLabel) {
    for (CompiledEdge edge : edges) {
        if (FlowEdgeType.DIRECT.equals(edge.getType()) && matchLabel(edge, edgeLabel)) {
            return edge;
        }
    }
    return null;
}

/**
 * 选择 userSay 边。
 *
 * @param edges 当前节点出边列表
 * @param edgeLabel 节点执行结果标签
 * @return 命中的 userSay 边
 */
private CompiledEdge selectUserSayEdge(List<CompiledEdge> edges, String edgeLabel) {
    for (CompiledEdge edge : edges) {
        if (FlowEdgeType.USER_SAY.equals(edge.getType()) && matchLabel(edge, edgeLabel)) {
            return edge;
        }
    }
    return null;
}

/**
 * 选择 condition 边，非默认条件优先，默认条件最后兜底。
 *
 * @param edges 当前节点出边列表
 * @param context 流程执行上下文
 * @return 命中的 condition 边
 */
private CompiledEdge selectConditionEdge(List<CompiledEdge> edges, FlowExecutionContext context) {
    CompiledEdge defaultConditionEdge = null;
    for (CompiledEdge edge : edges) {
        if (!FlowEdgeType.CONDITION.equals(edge.getType())) {
            continue;
        }
        if (edge.getCondition() != null && edge.getCondition().isDefaultCondition()) {
            defaultConditionEdge = edge;
            continue;
        }
        if (conditionExpressionEvaluator.evaluate(edge.getCondition(), context.getVariableContext())) {
            return edge;
        }
    }
    return defaultConditionEdge;
}

/**
 * 选择 default 边。
 *
 * @param edges 当前节点出边列表
 * @return 命中的 default 边
 */
private CompiledEdge selectDefaultEdge(List<CompiledEdge> edges) {
    for (CompiledEdge edge : edges) {
        if (FlowEdgeType.DEFAULT.equals(edge.getType())) {
            return edge;
        }
    }
    return null;
}

/**
 * 判断边标签是否匹配。
 *
 * @param edge 边
 * @param edgeLabel 节点执行结果标签
 * @return 是否匹配
 */
private boolean matchLabel(CompiledEdge edge, String edgeLabel) {
    return edge.getLabel() == null || edge.getLabel().equals(edgeLabel);
}
```

Make the existing public `route` method call `selectEdge(edges, context, edgeLabel)` and keep current behavior: no edge命中时调用 `context.markFinished()`。

- [ ] **Step 4: Run router tests**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=EdgeRouterTest
```

Expected: PASS.

---

### Task 8: Update ReplyNodeExecutor For Typed Config

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/ReplyNodeExecutor.java`

- [ ] **Step 1: Replace raw config extraction with ReplyNodeConfig**

Add imports:

```java
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyType;
```

Replace `extractReplyText(node.getConfig())` usage with:

```java
ReplyNodeConfig config = node.getConfigAs(ReplyNodeConfig.class);
String replyText = buildReplyText(config);
```

Replace raw extraction helper with:

```java
/**
 * 根据回复节点配置构造回复内容。
 *
 * @param config 回复节点配置
 * @return 回复内容
 */
private String buildReplyText(ReplyNodeConfig config) {
    if (config == null) {
        return "";
    }
    if (ReplyType.LLM.equals(config.getType())) {
        return config.getPrompt() == null ? "" : config.getPrompt();
    }
    return config.getReply() == null ? "" : config.getReply();
}
```

- [ ] **Step 2: Run focused tests**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest,EdgeRouterTest,ConditionExpressionEvaluatorTest
```

Expected: PASS. If compilation fails because another executor assumes `Object config`, update that executor to use either `getConfig()` as `BaseNodeConfig` or `getConfigAs(SpecificConfig.class)` without changing its业务桩行为。

---

### Task 9: Final Verification And Review

**Files:**
- Review: all production and test files touched in this plan

- [ ] **Step 1: Run targeted test suite**

Run from `textengine-chat-graph`:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CanvasFlowCompilerTest,ConditionExpressionEvaluatorTest,EdgeRouterTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 2: Run module tests if targeted suite passes**

Run from `textengine-chat-graph`:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe
```

Expected: `BUILD SUCCESS` or failures unrelated to files touched by this plan. If unrelated failures appear, capture failing test class names and first failure message in the handoff response.

- [ ] **Step 3: Inspect git diff without reverting user work**

Run from repository root:

```bash
git diff -- textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/FlowNodeType.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompiler.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/expression/ConditionExpressionEvaluator.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/runtime/EdgeRouter.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/ReplyNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/testsupport textengine-chat-graph/src/test/resources/flows
```

Expected: diff only contains strong typed config, compiled condition, routing, and tests described in this plan.

## Self-Review

- Spec coverage: plan covers removal of `CompiledNode.Object config`、compile-time typed config parsing、`FlowNodeType.code` 与 PRD/YAML 对齐且不引入 `prdCode`、`FlowNodeType` config class relationship without `toConfig(Object)`、YAML 到数据库 `configContent` JSON 测试工具、Aviator condition compile、runtime condition evaluation、reply executor typed config access、targeted tests.
- Placeholder scan: plan contains concrete file paths, commands, method signatures, class names, and expected outcomes. It intentionally avoids deferred work markers.
- Type consistency: `CompiledNode.getConfig()` returns `BaseNodeConfig`; `CompiledNode.getConfigAs(Class<T>)` returns typed config; `CompiledEdge.getCondition()` returns `CompiledCondition`; `ConditionExpressionEvaluator.compileCondition(String)` and `evaluate(CompiledCondition, VariableContext)` are used consistently by compiler and router.

## Execution Handoff

Plan complete and saved to `docs/superpowers/plans/2026-05-09-typed-flow-compile-plan.md`. Two execution options:

1. Subagent-Driven (recommended) - dispatch a fresh subagent per task, review between tasks, fast iteration
2. Inline Execution - execute tasks in this session using executing-plans, batch execution with checkpoints

Which approach?
