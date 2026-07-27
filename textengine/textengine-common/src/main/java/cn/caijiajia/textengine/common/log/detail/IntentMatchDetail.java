package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 意图匹配日志详情。
 * <p>
 * 对应事件类型 {@code INTENT_MATCH}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntentMatchDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 匹配级别。
     * 枚举：EXACT（精确匹配）/ CONTAINS（模糊匹配）/ NONE（未匹配）
     */
    private String matchLevel;
}
