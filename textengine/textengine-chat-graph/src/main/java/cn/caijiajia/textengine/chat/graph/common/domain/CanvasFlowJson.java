package cn.caijiajia.textengine.chat.graph.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 画布流程 JSON 根对象。
 * <p>
 * 对应前端画布编辑器导出的完整流程 JSON 结构。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CanvasFlowJson {

    /** JSON schema版本 */
    private String schemaVersion;

    /** 流程编码 */
    private String flowCode;

    /** 流程名称 */
    private String flowName;

    /** 开始节点ID */
    private String startNodeId;

    /** 节点列表 */
    private List<CanvasNodeJson> nodes;

    /** 边列表 */
    private List<CanvasEdgeJson> edges;
}
