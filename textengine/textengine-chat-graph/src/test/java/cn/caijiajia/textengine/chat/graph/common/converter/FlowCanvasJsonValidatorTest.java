package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import com.alibaba.fastjson.JSON;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 画布 JSON 校验器单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class FlowCanvasJsonValidatorTest {

    /** 被测画布 JSON 校验器 */
    private final FlowCanvasJsonValidator validator = new FlowCanvasJsonValidator();

    /**
     * 验证合法的最小流程画布可以通过校验。
     */
    @Test
    public void validateShouldPassWhenCanvasIsMinimalValidFlow() {
        validator.validate(validFlow());
    }

    /**
     * 验证缺少开始节点时拒绝画布。
     */
    @Test(expected = IllegalArgumentException.class)
    public void validateShouldRejectWhenStartNodeMissing() {
        CanvasFlowJson flow = validFlow();
        flow.setStartNodeId("missing");

        validator.validate(flow);
    }

    /**
     * 验证重复节点 ID 会被拒绝，避免编译索引覆盖。
     */
    @Test(expected = IllegalArgumentException.class)
    public void validateShouldRejectDuplicateNodeId() {
        CanvasFlowJson flow = validFlow();
        flow.setNodes(Arrays.asList(
                node("start", FlowNodeType.START),
                node("start", FlowNodeType.REPLY)
        ));

        validator.validate(flow);
    }

    /**
     * 验证边指向不存在节点时拒绝画布。
     */
    @Test(expected = IllegalArgumentException.class)
    public void validateShouldRejectEdgeWithUnknownTarget() {
        CanvasFlowJson flow = validFlow();
        flow.setEdges(Collections.singletonList(edge("e1", "start", "missing", FlowEdgeType.DIRECT)));

        validator.validate(flow);
    }

    /**
     * 验证 START 节点 inputs 中每个参数必须声明 type。
     */
    @Test(expected = IllegalArgumentException.class)
    public void validateShouldRejectStartInputMissingType() {
        Map<String, Object> inputNoType = new HashMap<>();
        inputNoType.put("name", "uid");
        inputNoType.put("desc", "用户ID");

        Map<String, Object> startConfig = new HashMap<>();
        startConfig.put("inputs", Collections.singletonList(inputNoType));

        CanvasFlowJson flow = validFlow();
        flow.getNodes().get(0).setConfig(startConfig);

        validator.validate(flow);
    }

    /**
     * 验证 START 节点 inputs 中声明 type 的可以通过校验。
     */
    @Test
    public void validateShouldPassStartInputWithType() {
        Map<String, Object> inputWithType = new HashMap<>();
        inputWithType.put("name", "uid");
        inputWithType.put("type", "string");
        inputWithType.put("desc", "用户ID");

        Map<String, Object> startConfig = new HashMap<>();
        startConfig.put("inputs", Collections.singletonList(inputWithType));

        CanvasFlowJson flow = validFlow();
        flow.getNodes().get(0).setConfig(startConfig);

        validator.validate(flow);
    }

    /**
     * 验证 FILL_SLOT 节点 slots 中每个参数必须声明 type。
     */
    @Test(expected = IllegalArgumentException.class)
    public void validateShouldRejectFillSlotMissingType() {
        Map<String, Object> slotNoType = new HashMap<>();
        slotNoType.put("name", "city");
        slotNoType.put("desc", "城市");

        Map<String, Object> fillSlotConfig = new HashMap<>();
        fillSlotConfig.put("slots", Collections.singletonList(slotNoType));

        CanvasFlowJson flow = validFlow();
        flow.getNodes().get(1).setType(FlowNodeType.FILL_SLOT.getCode());
        flow.getNodes().get(1).setConfig(fillSlotConfig);

        validator.validate(flow);
    }

    private CanvasFlowJson validFlow() {
        return CanvasFlowJson.builder()
                .flowCode("flow_demo")
                .flowName("演示流程")
                .startNodeId("start")
                .nodes(Arrays.asList(
                        node("start", FlowNodeType.START),
                        node("reply", FlowNodeType.REPLY),
                        node("return", FlowNodeType.RETURN)
                ))
                .edges(Arrays.asList(
                        edge("e1", "start", "reply", FlowEdgeType.DIRECT),
                        edge("e2", "reply", "return", FlowEdgeType.DIRECT)
                ))
                .build();
    }

    private CanvasNodeJson node(String id, FlowNodeType type) {
        return CanvasNodeJson.builder().id(id).type(type.getCode()).name(id).build();
    }

    private CanvasEdgeJson edge(String id, String source, String target, FlowEdgeType type) {
        return CanvasEdgeJson.builder().id(id).source(source).target(target).type(type.getCode()).build();
    }
}
