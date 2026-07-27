package cn.caijiajia.textengine.chat.graph.engine.context.node;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 参数收集快照。
 * <p>
 * 被 CallApiNodeContext 和 FillSlotNodeContext 共用，
 * 记录多轮参数收集过程中各参数的填充状态。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollectedParamsSnapshot {

    /** 参数列表 */
    @Builder.Default
    private List<CollectedParam> params = new ArrayList<>();

    /** 是否全部已填充 */
    @Builder.Default
    private boolean allFilled = false;
}
