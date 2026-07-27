package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会话关闭日志详情。
 * <p>
 * 对应事件类型 {@code SESSION_CLOSE}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionCloseDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 结束原因。
     * 枚举值见 FinishReason
     */
    private String sessionCloseReason;
}
