package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * API数据定义。
 * <p>
 * 对应 FlowStatisticType.API_DATA 列表中的元素。
 * 记录流程中调用的 API 服务信息。
 * <p>
 * 优化设计：只记录服务编码和关联节点，API 字段信息（input/output）在查询时按需获取。
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiDataDefinition {

    /**
     * 服务编码。
     * <p>
     * API 服务的唯一标识，如 rVasOrderList。
     */
    private String serviceCode;

    /**
     * 调用该 API 的节点列表。
     * <p>
     * 支持多节点调用同一 API 的情况，按调用顺序记录。
     */
    @Builder.Default
    private List<NodeRef> sourceNodes = new ArrayList<>();

    /**
     * 添加调用节点。
     *
     * @param nodeRef 节点引用
     */
    public void addSourceNode(NodeRef nodeRef) {
        if (sourceNodes == null) {
            sourceNodes = new ArrayList<>();
        }
        sourceNodes.add(nodeRef);
    }
}
