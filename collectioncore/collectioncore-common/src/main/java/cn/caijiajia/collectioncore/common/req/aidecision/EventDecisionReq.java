package cn.caijiajia.collectioncore.common.req.aidecision;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 事件决策触发请求
 * <p>
 * 供上层业务逻辑在消费相关事件时调用 EventDecisionService.triggerEvent 时使用，
 * 封装事件触发小脑决策的全部输入参数。
 * </p>
 *
 * @author claude
 * @date 2026/05/18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventDecisionReq {

    /**
     * 案件号（必填）
     */
    private String caseId;

    /**
     * 用户 ID（可选）
     */
    private String uid;

    /**
     * 事件类型（必填）
     *
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.EventType
     */
    private String eventType;

    /**
     * 动作 ID（ACTION_RESULT 时必填）
     */
    private String actionId;

    /**
     * 执行结果码（可选）
     */
    private String resultCode;

    /**
     * 附加详情（可选）
     */
    private Object detail;

    /**
     * 事件发生时间，ISO8601 格式（可选，不传则使用当前时间）
     */
    private String occurredAt;
}
