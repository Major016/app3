package cn.caijiajia.textengine.common.log.detail;

/**
 * 子流程返回日志详情。
 * <p>
 * 对应事件类型 {@code SUB_FLOW_RETURN}。无特定参数，
 * 返回变量由父流程合并子流程输出后产生的 VAR_CHANGE 记录。
 *
 * @author AI
 * @since 2026-05-14
 */
public class SubFlowReturnDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;
}
