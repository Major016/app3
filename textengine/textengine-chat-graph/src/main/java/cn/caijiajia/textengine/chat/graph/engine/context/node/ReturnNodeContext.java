package cn.caijiajia.textengine.chat.graph.engine.context.node;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * 返回节点上下文。
 * <p>
 * 存储 return 节点执行过程中产生的中间状态：
 * - 已解析的输出值（按 outputs 配置从变量上下文取值后的结果）
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ReturnNodeContext extends BaseNodeContext {

    /** 已解析的返回值：key=输出参数名, value=取值结果 */
    private Map<String, Object> resolvedOutputs;
}
