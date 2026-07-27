package cn.caijiajia.textengine.chat.graph.engine.node.callapi;

import cn.caijiajia.textengine.chat.graph.engine.context.node.BaseNodeContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * API调用节点上下文。
 * <p>
 * 存储 call_api 节点执行过程中产生的中间状态：
 * - 参数收集快照（多轮收集时的中间状态）
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CallApiNodeContext extends BaseNodeContext {

    /** 参数收集快照 */
    private CollectedParamsSnapshot collectedParams;
}
