package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * 画布 JSON 清理器单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class FlowCanvasJsonSanitizerTest {

    /** 被测画布 JSON 清理器。 */
    private final FlowCanvasJsonSanitizer sanitizer = new FlowCanvasJsonSanitizer();

    /**
     * 验证存储清理会移除节点画布位置。
     */
    @Test
    public void testSanitizeForStorage_removesPosition() {
        CanvasNodeJson node = nodeWithPosition();
        CanvasFlowJson flow = CanvasFlowJson.builder().nodes(Collections.singletonList(node)).build();

        sanitizer.sanitizeForStorage(flow);

        assertNull(node.getPosition());
    }

    /**
     * 验证存储清理不会改变流程和节点业务字段。
     */
    @Test
    public void testSanitizeForStorage_preservesOtherFields() {
        Map<String, Object> config = new HashMap<>();
        config.put("content", "hello");
        CanvasNodeJson node = CanvasNodeJson.builder()
                .id("reply_1")
                .type("reply")
                .name("回复")
                .position(position())
                .config(config)
                .build();
        CanvasFlowJson flow = CanvasFlowJson.builder()
                .flowCode("flow_demo")
                .flowName("演示流程")
                .nodes(Collections.singletonList(node))
                .build();

        sanitizer.sanitizeForStorage(flow);

        assertEquals("flow_demo", flow.getFlowCode());
        assertEquals("演示流程", flow.getFlowName());
        assertEquals("reply", node.getType());
        assertEquals("回复", node.getName());
        assertEquals(config, node.getConfig());
    }

    /**
     * 验证空画布位置在清理后仍保持为空。
     */
    @Test
    public void testSanitizeForStorage_nullPositionStaysNull() {
        CanvasNodeJson node = CanvasNodeJson.builder()
                .id("start_1")
                .type("start")
                .name("开始")
                .build();
        CanvasFlowJson flow = CanvasFlowJson.builder().nodes(Collections.singletonList(node)).build();

        sanitizer.sanitizeForStorage(flow);

        assertNull(node.getPosition());
    }

    /**
     * 验证空节点列表在清理后仍保持为空。
     */
    @Test
    public void testSanitizeForStorage_nullNodes() {
        CanvasFlowJson flow = CanvasFlowJson.builder().flowCode("flow_demo").build();

        CanvasFlowJson result = sanitizer.sanitizeForStorage(flow);

        assertNull(result.getNodes());
    }

    /**
     * 验证空输入会直接返回空，兼容上游可选处理。
     */
    @Test
    public void testSanitizeForStorage_nullInput() {
        assertNull(sanitizer.sanitizeForStorage(null));
    }

    /**
     * 创建带画布位置的节点。
     *
     * @return 带画布位置的节点
     */
    private CanvasNodeJson nodeWithPosition() {
        return CanvasNodeJson.builder()
                .id("start_1")
                .type("start")
                .name("开始")
                .position(position())
                .build();
    }

    /**
     * 创建测试画布位置。
     *
     * @return 测试画布位置
     */
    private Map<String, Object> position() {
        Map<String, Object> position = new HashMap<>();
        position.put("x", 100);
        position.put("y", 200);
        return position;
    }
}
