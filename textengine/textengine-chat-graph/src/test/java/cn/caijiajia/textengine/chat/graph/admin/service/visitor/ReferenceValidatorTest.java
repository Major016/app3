package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.FlowYamlConstructor;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * ReferenceValidator 单元测试。
 * <p>
 * 通过 FlowYamlConstructor 解析 YAML，然后调用 FlowDefinition.validateProps() 测试校验逻辑。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
public class ReferenceValidatorTest {

    /**
     * 解析 YAML 并校验。
     *
     * @param yaml YAML 文本
     * @return 校验错误列表
     */
    private List<ValidationError> validate(String yaml) {
        FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
        Yaml yamlParser = new Yaml(constructor);
        FlowDefinition definition = yamlParser.loadAs(yaml, FlowDefinition.class);
        if (definition == null) {
            definition = new FlowDefinition();
        }
        List<ValidationError> errors = new ArrayList<>();
        errors.addAll(constructor.getErrors());
        errors.addAll(definition.validateProps());
        return errors;
    }

    // ======================== 全局校验测试 ========================

    @Test
    public void testMissingStartNode() {
        String yaml = "nodes:\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("start节点") &&
                "nodes".equals(e.getPath())));
    }

    @Test
    public void testMultipleStartNodes() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start1\n" +
                "    name: 入口1\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<start>\n" +
                "    code: start2\n" +
                "    name: 入口2\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("只能有一个start节点") &&
                "nodes".equals(e.getPath())));
    }

    @Test
    public void testEdgeTargetNotFound() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: not_exist\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("边目标节点") &&
                e.getMessage().contains("不存在") &&
                e.getPath().contains(".edges[")));
    }

    @Test
    public void testOrphanNode() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n" +
                "  - !<reply>\n" +
                "    code: orphan\n" +
                "    name: 孤立节点\n" +
                "    type: llm\n" +
                "    prompt: test\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("孤立节点") &&
                e.getPath().startsWith("nodes[")));
    }

    @Test
    public void testDuplicateNodeCode() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: start\n" +  // 重复的code
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("节点编码") &&
                e.getMessage().contains("重复") &&
                e.getPath().contains(".code")));
    }

    // ======================== 节点属性校验测试 ========================

    @Test
    public void testReplyNodeMissingType() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: reply\n" +
                "  - !<reply>\n" +
                "    code: reply\n" +
                "    name: 回复\n" +
                // 缺少type
                "    prompt: test\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("type不能为空") &&
                e.getPath().contains(".type")));
    }

    @Test
    public void testReplyNodeInvalidType() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: reply\n" +
                "  - !<reply>\n" +
                "    code: reply\n" +
                "    name: 回复\n" +
                "    type: invalid\n" +  // 无效的type，会被解析为null或不支持的值
                "    prompt: test\n";

        List<ValidationError> errors = validate(yaml);

        // 如果type解析失败，会有类型错误；如果解析成功但值无效，需要看ReplyType枚举
        assertFalse(errors.isEmpty());
    }

    @Test
    public void testCallApiNodeMissingService() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: api\n" +
                "  - !<callApi>\n" +
                "    code: api\n" +
                "    name: API调用\n" +
                // 缺少service
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: \"true\"\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("service不能为空") &&
                e.getPath().contains(".service")));
    }

    @Test
    public void testFillSlotNodeMissingSlots() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: fill\n" +
                "  - !<fillSlot>\n" +
                "    code: fill\n" +
                "    name: 收集信息\n" +
                // 缺少slots
                "    collectPrompt: 请输入\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: \"true\"\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("slots不能为空") &&
                e.getPath().contains(".slots")));
    }

    @Test
    public void testSubFlowNodeMissingSubFlowCode() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: sub\n" +
                "  - !<subFlow>\n" +
                "    code: sub\n" +
                "    name: 子流程\n" +
                // 缺少subFlowCode
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: \"true\"\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("subFlowCode不能为空") &&
                e.getPath().contains(".subFlowCode")));
    }

    @Test
    public void testEscalateNodeMissingTargetFlow() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: esc\n" +
                "  - !<escalate>\n" +
                "    code: esc\n" +
                "    name: 危级\n";
        // 缺少targetFlow

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("targetFlow不能为空") &&
                e.getPath().contains(".targetFlow")));
    }

    // ======================== 节点边校验测试 ========================

    @Test
    public void testStartNodeMissingEdge() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n";
        // 缺少边

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("缺少必需的direct边") &&
                e.getPath().contains(".edges")));
    }

    @Test
    public void testJudgementNodeMissingConditionEdge() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: check\n" +
                "  - !<judgement>\n" +
                "    code: check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<direct>\n" +  // 应该是condition
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        // judgement节点的边必须为condition类型
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("边必须为condition类型") &&
                e.getPath().contains(".edges[")));
    }

    @Test
    public void testReturnNodeHasEdge() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n" +
                "    edges:\n" +  // return节点不应该有边
                "      - !<direct>\n" +
                "        to: other\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("不允许有出边") &&
                e.getPath().contains(".edges")));
    }

    // ======================== 随路变量校验测试 ========================

    @Test
    public void testDuplicateVendorParam() {
        String yaml = "vendorParams:\n" +
                "  - name: uid\n" +
                "    desc: 用户ID\n" +
                "    type: string\n" +
                "  - name: uid\n" +  // 重复名称
                "    desc: 用户ID2\n" +
                "    type: string\n" +
                "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("随路变量名称") &&
                e.getMessage().contains("重复") &&
                e.getPath().startsWith("vendorParams[")));
    }

    // ======================== 有效流程测试 ========================

    @Test
    public void testValidFlow() {
        String yaml = "vendorParams:\n" +
                "  - name: uid\n" +
                "    desc: 用户ID\n" +
                "    type: string\n" +
                "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: check\n" +
                "  - !<judgement>\n" +
                "    code: check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: yes\n" +
                "        expression: \"true\"\n" +
                "      - !<condition>\n" +
                "        to: no\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: yes\n" +
                "    name: 是\n" +
                "  - !<return>\n" +
                "    code: no\n" +
                "    name: 否\n";

        List<ValidationError> errors = validate(yaml);

        assertTrue("Expected no errors but got: " + errors, errors.isEmpty());
    }

    // ======================== 错误信息友好性测试 ========================

    @Test
    public void testErrorMessageContainsNodeLabel() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: reply\n" +
                "  - !<reply>\n" +
                "    code: my_reply\n" +
                "    name: 我的回复\n" +
                // 缺少type
                "    prompt: test\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        ValidationError error = errors.stream()
                .filter(e -> e.getMessage().contains("type不能为空"))
                .findFirst()
                .orElse(null);
        assertNotNull(error);
        // 错误消息应该包含节点定位信息
        assertTrue("Error message should contain node label",
                error.getMessage().contains("节点我的回复（my_reply）"));
        // path应指向具体节点的type字段
        assertTrue("Path should point to node type field",
                error.getPath().contains(".type"));
    }

    // ======================== 条件表达式编译校验测试 ========================

    @Test
    public void testConditionEdgeInvalidExpression() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: check\n" +
                "  - !<judgement>\n" +
                "    code: check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: \"invalid == 'test' &&&\"\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("表达式编译失败") &&
                e.getPath().contains(".expression")));
    }

    @Test
    public void testConditionEdgeValidExpression() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: check\n" +
                "  - !<judgement>\n" +
                "    code: check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: yes\n" +
                "        expression: \"vendorParam.isLoggedIn == '1'\"\n" +
                "      - !<condition>\n" +
                "        to: no\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: yes\n" +
                "    name: 是\n" +
                "  - !<return>\n" +
                "    code: no\n" +
                "    name: 否\n";

        List<ValidationError> errors = validate(yaml);

        assertTrue("Expected no errors but got: " + errors, errors.isEmpty());
    }

    @Test
    public void testConditionEdgeDefaultBranchNoExpressionValidation() {
        // 默认分支（expression为null）不应进行编译校验
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: check\n" +
                "  - !<judgement>\n" +
                "    code: check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        // 默认分支不应报表达式编译错误
        assertFalse(errors.stream().anyMatch(e ->
                e.getMessage().contains("表达式编译失败")));
    }

    // ======================== StartNode inputs.type 必填校验测试 ========================

    @Test
    public void testStartNodeInputMissingType() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    inputs:\n" +
                "      - name: orderId\n" +
                "        desc: 订单ID\n" +
                // 缺少 type
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("type必须显式声明") &&
                e.getPath().contains(".inputs[")));
    }

    @Test
    public void testStartNodeInputWithType() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    inputs:\n" +
                "      - name: orderId\n" +
                "        desc: 订单ID\n" +
                "        type: string\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertTrue("Expected no errors but got: " + errors, errors.isEmpty());
    }

    // ======================== CallApiNode exceptionHandling 必填校验测试 ========================

    @Test
    public void testCallApiNodeMissingExceptionHandling() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: api\n" +
                "  - !<callApi>\n" +
                "    code: api\n" +
                "    name: API调用\n" +
                "    service: testService\n" +
                "    exceptionReply: 服务异常\n" +
                // 缺少 exceptionHandling
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: \"true\"\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage().contains("exceptionHandling不能为空") &&
                e.getPath().contains(".exceptionHandling")));
    }

    @Test
    public void testCallApiNodeWithExceptionHandling() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: api\n" +
                "  - !<callApi>\n" +
                "    code: api\n" +
                "    name: API调用\n" +
                "    service: testService\n" +
                "    exceptionHandling: exitFlow\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: \"true\"\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validate(yaml);

        // exceptionHandling 有值，不应报错
        assertFalse(errors.stream().anyMatch(e ->
                e.getMessage().contains("exceptionHandling不能为空")));
    }
}
