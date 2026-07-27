package cn.caijiajia.textengine.chat.graph.engine.compile.domain;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 编译后的流程边。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompiledEdge {

    /** 边ID */
    private String id;

    /** 源节点ID */
    private String source;

    /** 目标节点ID */
    private String target;

    /** 边类型 */
    private FlowEdgeType type;

    /** 边标签 */
    private String label;

    /** 编译后的条件表达式。 */
    private CompiledCondition condition;

    /** 用户说法（用于意图匹配） */
    private String userSay;
}
