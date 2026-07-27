package cn.caijiajia.collectioncore.convert.aiaction;

import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.collectioncore.common.req.aidecision.EventDecisionReq;
import cn.caijiajia.collectioncore.domain.bo.aiaction.*;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.domain.enums.aiaction.EventExecuteStatus;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType;
import cn.caijiajia.collectioncore.domain.enums.aidecision.EventType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import cn.caijiajia.collectioncore.util.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;


/**
 * ai策略事件&动作转换类
 *
 * @author yaosongbing
 **/
public class AiDecisionActionConvert {


    /**
     * 系统校验失败回调on_event
     *
     * @param record record
     * @param detail detail
     * @return EventDecisionReq
     */
    public static EventDecisionReq convertFailActionEventDecision(ActionExecuteRecord record, Object detail) {
        EventDecisionReq eventDecisionReq = buildActionDecisionReq(record);
        fillFailActionResult(eventDecisionReq, record.getActionType(), detail);
        return eventDecisionReq;
    }


    /**
     * 系统校验失败回调on_event
     *
     * @param record     record
     * @param failReason failReason
     * @return EventDecisionReq
     */
    public static EventDecisionReq convertFailActionEventDecision(ActionExecuteRecord record, String failReason) {
        EventDecisionReq eventDecisionReq = buildActionDecisionReq(record);
        fillFailActionResult(eventDecisionReq, record.getActionType(), failReason);
        return eventDecisionReq;
    }


    /**
     * 动作执行成功回调on_event
     *
     * @param record record
     * @param detail 附加详情
     * @return EventDecisionReq
     */
    public static EventDecisionReq convertSuccessActionEventDecision(ActionExecuteRecord record, Object detail) {
        EventDecisionReq eventDecisionReq = buildActionDecisionReq(record);
        fillSuccessActionResult(eventDecisionReq, record.getActionType(), detail);
        return eventDecisionReq;
    }


    /**
     * buildActionDecisionReq
     *
     * @param record record
     * @return EventDecisionReq
     */
    private static EventDecisionReq buildActionDecisionReq(ActionExecuteRecord record) {
        EventDecisionReq eventDecisionReq = new EventDecisionReq();
        eventDecisionReq.setCaseId(record.getCaseId());
        eventDecisionReq.setUid(record.getUid());
        eventDecisionReq.setEventType(EventType.ACTION_RESULT.getCode());
        eventDecisionReq.setActionId(record.getActionId());
        eventDecisionReq.setOccurredAt(DateUtil.convertDateToStr(new Date(), DateUtil.DATETIME_FORMAT));
        return eventDecisionReq;
    }


    /**
     * 根据动作类型填充失败结果
     *
     * @param eventDecisionReq eventDecisionReq
     * @param actionTypeCode   动作类型编码
     * @param failReason       失败原因
     */
    private static void fillFailActionResult(EventDecisionReq eventDecisionReq, String actionTypeCode, Object failReason) {
        ActionType actionType = ActionType.valueOf(actionTypeCode);

        boolean isFailReason = failReason instanceof String;


        switch (actionType) {
            case CALL_SELF:
            case CALL_THIRD:
                eventDecisionReq.setResultCode("外呼失败");
                if (isFailReason) {
                    eventDecisionReq.setDetail(AiCallDetail.builder().failReason(failReason.toString()).build());
                } else {
                    eventDecisionReq.setDetail(failReason);
                }

                break;
            case DEDUCTION:
                eventDecisionReq.setResultCode("扣款失败");
                if (isFailReason) {
                    eventDecisionReq.setDetail(ManualDeductDetail.builder().failReason(failReason.toString()).build());
                } else {
                    eventDecisionReq.setDetail(failReason);
                }

                break;
            case SEND_SMS:
                eventDecisionReq.setResultCode("短信发送失败");
                if (isFailReason) {
                    eventDecisionReq.setDetail(SmsDetail.builder().failReason(failReason.toString()).build());
                } else {
                    eventDecisionReq.setDetail(failReason);
                }
                break;
            default:
                break;
        }
    }

    /**
     * 根据动作类型填充成功结果
     *
     * @param eventDecisionReq eventDecisionReq
     * @param actionTypeCode   动作类型编码
     * @param detail           详情
     */
    private static void fillSuccessActionResult(EventDecisionReq eventDecisionReq, String actionTypeCode, Object detail) {
        ActionType actionType = ActionType.valueOf(actionTypeCode);
        switch (actionType) {
            case CALL_SELF:
            case CALL_THIRD:
                eventDecisionReq.setResultCode("外呼成功");
                break;
            case DEDUCTION:
                eventDecisionReq.setResultCode("扣款成功");
                break;
            case SEND_SMS:
                eventDecisionReq.setResultCode("短信发送成功");
                break;
            default:
                break;
        }
        eventDecisionReq.setDetail(detail);
    }


    /**
     * 事件消息执行对象
     *
     * @param message 事件消息
     * @return EventExecuteRecord
     */
    public static EventExecuteRecord convertEventRecord(EventMessage message) {
        EventExecuteRecord eventExecuteRecord = new EventExecuteRecord();
        eventExecuteRecord.setEventId(message.getEventTrackId());
        eventExecuteRecord.setEventTime(DateUtil.convertDateToStr(new Date(message.getEventTime()), DateUtil.DATETIME_FORMAT));
        eventExecuteRecord.setUid(message.getEventSubjectId());
        eventExecuteRecord.setEventType(message.getEventCode());
        eventExecuteRecord.setExecuteStatus(EventExecuteStatus.EXECUTE.name());
        eventExecuteRecord.setEventJson(message.getConvertedMessage().toJSONString());
        return eventExecuteRecord;

    }

    /**
     * 事件执行失败回调on_event
     *
     * @param record     record
     * @param failReason failReason
     * @return EventDecisionReq
     */
    public static EventDecisionReq convertFailEventDecision(EventExecuteRecord record, String failReason) {
        EventDecisionReq eventDecisionReq = buildEventDecisionReq(record);
        fillFailEventResult(eventDecisionReq, record.getEventType(), failReason);
        return eventDecisionReq;
    }

    /**
     * 事件执行成功回调on_event
     *
     * @param record     record
     * @param detail     附加详情
     * @return EventDecisionReq
     */
    public static EventDecisionReq convertSuccessEventDecision(EventExecuteRecord record, Object detail) {
        EventDecisionReq eventDecisionReq = buildEventDecisionReq(record);
        fillSuccessEventResult(eventDecisionReq, record.getEventType(), detail);
        return eventDecisionReq;
    }

    /**
     * 构建事件决策请求基础信息
     *
     * @param record 事件执行记录
     * @return EventDecisionReq
     */
    private static EventDecisionReq buildEventDecisionReq(EventExecuteRecord record) {
        EventDecisionReq eventDecisionReq = new EventDecisionReq();
        eventDecisionReq.setCaseId(record.getCustomerNo());
        eventDecisionReq.setUid(record.getUid());
        eventDecisionReq.setEventType(convertDecisionEventType(record.getEventType()));
        eventDecisionReq.setOccurredAt(record.getEventTime());
        return eventDecisionReq;
    }

    /**
     * 根据事件类型填充失败结果
     *
     * @param eventDecisionReq eventDecisionReq
     * @param eventTypeCode    事件类型编码
     * @param failReason       失败原因
     */
    private static void fillFailEventResult(EventDecisionReq eventDecisionReq, String eventTypeCode, String failReason) {
        AiDecisionEventType eventType = AiDecisionEventType.parseAiDecisionEventType(eventTypeCode);
        if (eventType == null) {
            eventDecisionReq.setResultCode("事件执行失败");
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("failReason", failReason);
            eventDecisionReq.setDetail(jsonObject);
            return;
        }
        switch (eventType) {
            case LOGIN:
                eventDecisionReq.setResultCode("登录事件失败");
                eventDecisionReq.setDetail(LoginEventDetail.builder().failReason(failReason).build());
                break;
            case USR_RPY:
                eventDecisionReq.setResultCode("还款事件失败");
                eventDecisionReq.setDetail(RePayEventDetail.builder().failReason(failReason).build());
                break;
            case CASE_STOP:
                eventDecisionReq.setResultCode("停催事件失败");
                eventDecisionReq.setDetail(CaseStopEventDetail.builder().failReason(failReason).build());
                break;
            default:
                break;
        }
    }

    /**
     * 根据事件类型填充成功结果
     *
     * @param eventDecisionReq eventDecisionReq
     * @param eventTypeCode    事件类型编码
     * @param detail           详情
     */
    private static void fillSuccessEventResult(EventDecisionReq eventDecisionReq, String eventTypeCode, Object detail) {
        AiDecisionEventType eventType = AiDecisionEventType.parseAiDecisionEventType(eventTypeCode);
        if (Objects.isNull(eventType)) {
            eventDecisionReq.setResultCode("事件执行成功");
            eventDecisionReq.setDetail(detail);
            return;
        }
        switch (eventType) {
            case LOGIN:
                eventDecisionReq.setResultCode("登录事件执行成功");
                break;
            case USR_RPY:
                eventDecisionReq.setResultCode("还款事件执行成功");
                break;
            case CASE_STOP:
                eventDecisionReq.setResultCode("停催事件执行成功");
                break;
            default:
                eventDecisionReq.setResultCode("事件执行成功");
                break;
        }
        eventDecisionReq.setDetail(detail);
    }

    /**
     * 外部业务事件类型转换为小脑on_event事件类型
     *
     * @param eventTypeCode 外部业务事件类型
     * @return 小脑事件类型
     */
    private static String convertDecisionEventType(String eventTypeCode) {
        AiDecisionEventType eventType = AiDecisionEventType.parseAiDecisionEventType(eventTypeCode);
        if (Objects.isNull(eventType)) {
            return StringUtils.EMPTY;
        }
        switch (eventType) {
            case LOGIN:
                return EventType.APP_LOGIN.getCode();
            case USR_RPY:
                return EventType.REPAYMENT_SUCCESS.getCode();
            case CASE_STOP:
                return EventType.STOP_COLLECTION.getCode();
            default:
                return StringUtils.EMPTY;
        }
    }





}
