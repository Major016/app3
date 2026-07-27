package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程结构统计。
 * <p>
 * 对应 FlowStatisticType.STRUCTURE，统计流程的基本结构信息：
 * 节点数、连线数、API调用数。
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StructureStatistics {

    /**
     * 节点总数。
     */
    private Integer nodeCount;

    /**
     * 连线总数。
     */
    private Integer edgeCount;

    /**
     * API调用总数。
     */
    private Integer apiCount;
}
