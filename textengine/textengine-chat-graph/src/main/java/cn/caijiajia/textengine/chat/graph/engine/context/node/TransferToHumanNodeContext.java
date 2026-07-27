package cn.caijiajia.textengine.chat.graph.engine.context.node;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * 转人工节点上下文。
 * <p>
 * 存储 transfer_to_human 节点执行过程中产生的中间状态：
 * - 渲染后的话术文本
 * - 已解析的传递参数
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class TransferToHumanNodeContext extends BaseNodeContext {

    /** 渲染后的结束话术 */
    private String renderedReply;

    /** 已解析的转人工传递参数：key=参数名, value=解析后的值 */
    private Map<String, Object> resolvedTransferParams;
}
