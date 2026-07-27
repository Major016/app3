package cn.caijiajia.textengine.chat.graph.engine.compile.domain;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 编译后的流程定义。
 * <p>
 * 提供节点和边的快速索引查询，供引擎执行时使用。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompiledFlowDefinition {

    /** 流程版本ID */
    private Long flowVersionId;

    /** 流程编码 */
    private String flowCode;

    /** 流程名称 */
    private String flowName;

    /** 流程级别 */
    private String flowLevel;

    /** 版本号 */
    private Integer version;

    /** 版本状态，用于推断 InstanceType */
    private FlowVersionStatus flowVersionStatus;

    /** 开始节点ID */
    private String startNodeId;

    /** 节点索引：nodeId -> CompiledNode */
    private Map<String, CompiledNode> nodeIndex;

    /** 出边索引：sourceNodeId -> List<CompiledEdge> */
    private Map<String, List<CompiledEdge>> outgoingEdgeIndex;

    /**
     * 根据节点ID获取编译后的节点。
     *
     * @param nodeId 节点ID
     * @return 编译后的节点，不存在则返回null
     */
    public CompiledNode getNode(String nodeId) {
        return nodeIndex != null ? nodeIndex.get(nodeId) : null;
    }

    /**
     * 获取指定节点的出边列表。
     *
     * @param nodeId 节点ID
     * @return 出边列表，不存在则返回空列表
     */
    public List<CompiledEdge> getOutgoingEdges(String nodeId) {
        if (outgoingEdgeIndex == null) {
            return Collections.emptyList();
        }
        return outgoingEdgeIndex.getOrDefault(nodeId, Collections.emptyList());
    }
}
