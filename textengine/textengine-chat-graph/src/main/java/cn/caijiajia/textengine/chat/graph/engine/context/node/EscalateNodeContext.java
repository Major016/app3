package cn.caijiajia.textengine.chat.graph.engine.context.node;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * 升级机器人节点上下文。
 * <p>
 * 存储 escalate 节点执行过程中产生的中间状态：
 * - 渲染后的话术文本
 * - 已解析的升级传递参数
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class EscalateNodeContext extends BaseNodeContext {

    /** 渲染后的结束话术 */
    private String renderedReply;

    /** 已解析的升级传递参数：key=参数名, value=解析后的值 */
    private Map<String, Object> resolvedEscalateParams;
}
