package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 边跳转日志详情。
 * <p>
 * 对应事件类型 {@code EDGE_JUMP}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EdgeJumpDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 边类型。
     * 枚举：USER_SAY（用户意图）/ CONDITION（条件分支）/ DEFAULT（默认分支）/ DIRECT（直连）
     */
    private String edgeType;

    /**
     * 跳转目标节点 code
     */
    private String targetNodeCode;

    /**
     * 跳转目标节点名称
     */
    private String targetNodeName;
}
