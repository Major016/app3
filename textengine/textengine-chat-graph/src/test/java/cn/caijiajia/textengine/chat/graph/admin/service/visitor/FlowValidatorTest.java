package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.config.dto.ValidationError;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * FlowValidator 单元测试。
 * <p>
 * 通过 Walker 的 validateOnly 方法测试校验逻辑。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
public class FlowValidatorTest {

    private FlowDefinitionWalker walker;

    @Before
    public void setUp() {
        walker = new FlowDefinitionWalker();
    }

    // ======================== 全局校验测试 ========================

    @Test
    public void testMissingStartNode() {
        String yaml = "nodes:\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MISSING_START_NODE".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MULTIPLE_START_NODES".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "EDGE_TARGET_NOT_FOUND".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "ORPHAN_NODE".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "DUPLICATE_NODE_CODE".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MISSING_FIELD".equals(e.getCode())));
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
                "    type: invalid\n" +  // 无效的type
                "    prompt: test\n";

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "INVALID_FIELD".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MISSING_FIELD".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MISSING_FIELD".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MISSING_FIELD".equals(e.getCode())));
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
                "    name: 升级\n";
        // 缺少targetFlow

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MISSING_FIELD".equals(e.getCode())));
    }

    // ======================== 节点边校验测试 ========================

    @Test
    public void testStartNodeMissingEdge() {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n";
        // 缺少边

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MISSING_EDGE".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "MISSING_EDGE".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "EDGE_NOT_ALLOWED".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> "DUPLICATE_VENDOR_PARAM".equals(e.getCode())));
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

        List<ValidationError> errors = walker.validateOnly(yaml);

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

        List<ValidationError> errors = walker.validateOnly(yaml);

        assertFalse(errors.isEmpty());
        ValidationError error = errors.stream()
                .filter(e -> "MISSING_FIELD".equals(e.getCode()))
                .findFirst()
                .orElse(null);
        assertNotNull(error);
        // 错误消息应该包含节点定位信息
        assertTrue("Error message should contain node label",
                error.getMessage().contains("节点我的回复（my_reply）"));
    }
}
