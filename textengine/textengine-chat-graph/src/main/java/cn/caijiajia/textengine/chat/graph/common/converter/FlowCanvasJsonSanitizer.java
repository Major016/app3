package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 画布 JSON 清理器。
 * <p>
 * 清理前端专属字段（如 position），用于存储前处理。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowCanvasJsonSanitizer {

    /**
     * 清理画布 JSON 用于存储：移除节点的 position 属性等前端专属字段。
     *
     * @param canvasFlowJson 原始画布JSON
     * @return 清理后的画布JSON
     */
    public CanvasFlowJson sanitizeForStorage(CanvasFlowJson canvasFlowJson) {
        if (canvasFlowJson == null) {
            return null;
        }
        List<CanvasNodeJson> nodes = canvasFlowJson.getNodes();
        if (nodes != null) {
            for (CanvasNodeJson node : nodes) {
                node.setPosition(null);
            }
        }
        return canvasFlowJson;
    }
}
