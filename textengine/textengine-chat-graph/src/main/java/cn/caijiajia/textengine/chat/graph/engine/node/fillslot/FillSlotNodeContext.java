package cn.caijiajia.textengine.chat.graph.engine.node.fillslot;

import cn.caijiajia.textengine.chat.graph.engine.context.node.BaseNodeContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 信息收集节点上下文。
 * <p>
 * 存储 fillSlot 节点执行过程中产生的中间状态：
 * - 参数收集快照（多轮收集时的中间状态）
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class FillSlotNodeContext extends BaseNodeContext {

    /** 参数收集快照 */
    private CollectedParamsSnapshot collectedParams;
}
