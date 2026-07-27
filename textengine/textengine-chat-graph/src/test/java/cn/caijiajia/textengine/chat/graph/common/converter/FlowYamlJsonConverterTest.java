package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.domain.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * 画布 JSON 与 YAML 双向转换器单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class FlowYamlJsonConverterTest {

    /** 被测画布 JSON 与 YAML 双向转换器。 */
    private final FlowYamlJsonConverter converter = createConverter();

    /**
     * 验证合法 JSON 可以解析并通过校验。
     */
    @Test
    public void testParseJson_valid() {
        CanvasFlowJson result = converter.parseJson(JSON.toJSONString(validFlow()));

        assertEquals("flow_demo", result.getFlowCode());
        assertEquals(2, result.getNodes().size());
    }

    /**
     * 验证非法 JSON 会被校验器拒绝。
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseJson_invalid() {
        converter.parseJson("{}");
    }

    /**
     * 验证 JSON 转 YAML 后可再转回并保留关键字段。
     */
    @Test
    public void testJsonToYaml_roundTrip() {
        CanvasFlowJson flow = validFlow();

        String yaml = converter.jsonToYaml(flow);
        CanvasFlowJson result = converter.yamlToJson(yaml);

        assertEquals(flow.getFlowCode(), result.getFlowCode());
        assertEquals(flow.getStartNodeId(), result.getStartNodeId());
    }

    /**
     * 验证 YAML 转 JSON 会保留节点和边结构。
     */
    @Test
    public void testYamlToJson_preservesStructure() {
        String yaml = "flowCode: flow_demo\n"
                + "flowName: 演示流程\n"
                + "startNodeId: start_1\n"
                + "nodes:\n"
                + "- id: start_1\n"
                + "  type: start\n"
                + "  name: 开始\n"
                + "- id: reply_1\n"
                + "  type: reply\n"
                + "  name: 回复\n"
                + "edges:\n"
                + "- id: edge_1\n"
                + "  source: start_1\n"
                + "  target: reply_1\n"
                + "  type: direct\n"
                + "  label: 直连\n";

        CanvasFlowJson result = converter.yamlToJson(yaml);

        assertEquals("flow_demo", result.getFlowCode());
        assertEquals("start_1", result.getStartNodeId());
        assertEquals(2, result.getNodes().size());
        assertEquals(1, result.getEdges().size());
        assertEquals("start", result.getNodes().get(0).getType());
        assertEquals("direct", result.getEdges().get(0).getType());
        assertEquals("直连", result.getEdges().get(0).getLabel());
    }

    /**
     * 创建注入真实校验器的转换器。
     *
     * @return 注入真实校验器的转换器
     */
    private FlowYamlJsonConverter createConverter() {
        FlowYamlJsonConverter yamlJsonConverter = new FlowYamlJsonConverter();
        ReflectionTestUtils.setField(yamlJsonConverter, "validator", new FlowCanvasJsonValidator());
        return yamlJsonConverter;
    }

    /**
     * 创建合法最小流程画布。
     *
     * @return 合法最小流程画布
     */
    private CanvasFlowJson validFlow() {
        return CanvasFlowJson.builder()
                .flowCode("flow_demo")
                .flowName("演示流程")
                .startNodeId("start_1")
                .nodes(Arrays.asList(
                        CanvasNodeJson.builder()
                                .id("start_1")
                                .type("start")
                                .name("开始")
                                .build(),
                        CanvasNodeJson.builder()
                                .id("reply_1")
                                .type("reply")
                                .name("回复")
                                .build()
                ))
                .edges(Arrays.asList(
                        CanvasEdgeJson.builder()
                                .id("edge_1")
                                .source("start_1")
                                .target("reply_1")
                                .type("direct")
                                .label("直连")
                                .build()
                ))
                .build();
    }
}
