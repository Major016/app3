package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 进入子流程日志详情。
 * <p>
 * 对应事件类型 {@code SUB_FLOW_ENTER}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubFlowEnterDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 子流程 code
     */
    private String subFlowCode;

    /**
     * 子流程名称
     */
    private String subFlowName;

    /**
     * 子流程版本号；未配置或老日志为空
     */
    private String subFlowVersion;

    /**
     * 子流程入参快照。
     */
    private String inputParams;
}
