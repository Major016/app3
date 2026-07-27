package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 升级日志详情。
 * <p>
 * 对应事件类型 {@code ESCALATE}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EscalateDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 目标流程 code
     */
    private String escalateTarget;

    /**
     * 升级原因
     */
    private String transferReason;

    /**
     * 附带的业务参数
     */
    private Map<String, Object> params;

    /**
     * 目标流程编码。
     */
    private String targetFlowCode;
}
