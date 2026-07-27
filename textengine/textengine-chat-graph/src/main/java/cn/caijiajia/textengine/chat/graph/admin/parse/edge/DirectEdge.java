package cn.caijiajia.textengine.chat.graph.admin.parse.edge;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 直连边。
 * <p>
 * 对应 YAML 标签 !<direct>，表示无条件跳转到目标节点。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DirectEdge extends FlowEdge {

    @Override
    public FlowEdgeType getEdgeType() {
        return FlowEdgeType.DIRECT;
    }
}
