package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 转人工日志详情。
 * <p>
 * 对应事件类型 {@code TRANSFER_TO_HUMAN}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferToHumanDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 转人工原因
     */
    private String transferReason;

    /**
     * 附带的业务参数（技能组、优先级等）
     */
    private Map<String, Object> params;

    /**
     * 转人工目标队列。
     */
    private String targetQueue;
}
