package cn.caijiajia.collectioncore.service.aidecision;

import cn.caijiajia.collectioncore.common.req.aidecision.EventDecisionReq;
import cn.caijiajia.collectioncore.domain.enums.aidecision.EventType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * 事件决策服务
 * <p>
 * 供业务方在消费相关事件时调用，内部委托 CerebellumDecisionService.triggerOnEvent
 * 触发小脑事件驱动决策。
 * </p>
 *
 * @author claude
 * @date 2026/05/18
 */
@Service
@Slf4j
public class EventDecisionService {

    @Autowired
    private CerebellumDecisionService cerebellumDecisionService;

    /**
     * 事件发生时间格式化器
     */
    private static final DateTimeFormatter EVENT_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withZone(ZoneId.of("Asia/Shanghai"));

    /**
     * 事件触发小脑决策
     * <p>
     * 业务方在消费到相关事件（动作执行结果、还款、投诉等）时调用此方法，
     * 内部委托 CerebellumDecisionService.triggerOnEvent 触发小脑事件驱动决策。
     * </p>
     *
     * @param req 事件决策请求
     * @return 小脑同步响应，包含 action_serial；调用失败返回 null
     */
    public CerebellumDecisionService.CerebellumAckResponse triggerEvent(EventDecisionReq req) {
        if (req == null) {
            log.warn("triggerEvent: req 为空");
            return null;
        }

        String caseId = req.getCaseId();
        String eventTypeCode = req.getEventType();

        // 参数校验
        if (StringUtils.isBlank(caseId)) {
            log.warn("triggerEvent: caseId 为空");
            return null;
        }
        if (StringUtils.isBlank(eventTypeCode)) {
            log.warn("triggerEvent: eventType 为空, caseId={}", caseId);
            return null;
        }

        // 解析事件类型枚举
        EventType eventType = parseEventType(eventTypeCode);
        if (eventType == null) {
            log.warn("triggerEvent: 无法识别的事件类型 eventType={}, caseId={}", eventTypeCode, caseId);
            return null;
        }

        // occurredAt 为空时使用当前时间，格式：yyyy-MM-dd HH:mm:ss
        String occurredAt = req.getOccurredAt();
        if (StringUtils.isBlank(occurredAt)) {
            occurredAt = EVENT_TIME_FORMATTER.format(Instant.now());
        }

        log.info("事件触发小脑决策: caseId={}, eventType={}, actionId={}, occurredAt={}",
                caseId, eventTypeCode, req.getActionId(), occurredAt);

        // 委托 CerebellumDecisionService 触发事件
        return cerebellumDecisionService.triggerOnEvent(
                caseId,
                req.getUid(),
                eventType,
                req.getActionId(),
                req.getResultCode(),
                req.getDetail(),
                occurredAt
        );
    }

    /**
     * 解析事件类型枚举
     *
     * @param code 事件类型编码
     * @return EventType 枚举值，无法识别返回 null
     */
    private EventType parseEventType(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (EventType type : EventType.values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
