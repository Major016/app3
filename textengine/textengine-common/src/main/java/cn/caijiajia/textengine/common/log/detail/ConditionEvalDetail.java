package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 条件评估日志详情。
 * <p>
 * 对应事件类型 {@code CONDITION_EVAL}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConditionEvalDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 匹配级别。
     * 枚举：EXACT（通过）/ NONE（不通过）
     */
    private String matchLevel;
}
