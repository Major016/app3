package cn.caijiajia.collectioncore.service.aiaction;

import cn.caijiajia.collectioncore.common.req.aidecision.EventDecisionReq;
import cn.caijiajia.collectioncore.convert.aiaction.AiDecisionActionConvert;
import cn.caijiajia.collectioncore.domain.enums.aiaction.ActionExecuteStatus;
import cn.caijiajia.collectioncore.domain.enums.aiaction.EventExecuteStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import cn.caijiajia.collectioncore.repository.aidecision.ActionExecuteRepository;
import cn.caijiajia.collectioncore.repository.aidecision.EventExecuteRepository;
import cn.caijiajia.collectioncore.service.aidecision.EventDecisionService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * AiDecisionOnEventService
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class AiDecisionOnEventService {


    @Autowired
    private EventDecisionService eventDecisionService;

    @Autowired
    private ActionExecuteRepository actionExecuteRepository;

    @Autowired
    private EventExecuteRepository eventExecuteRepository;


    /**
     * 处理动作触发失败
     *
     * @param actionExecuteRecord 动作执行记录
     * @param failReason          失败原因
     */
    public EventDecisionReq handleExecuteActionFail(ActionExecuteRecord actionExecuteRecord, String failReason) {
        if (Objects.isNull(actionExecuteRecord)) {
            return null;
        }
        EventDecisionReq eventDecisionReq = AiDecisionActionConvert.convertFailActionEventDecision(actionExecuteRecord, failReason);

        ActionExecuteRecord updateRecord = ActionExecuteRecord.builder()
                .id(actionExecuteRecord.getId())
                .bizSerial(actionExecuteRecord.getBizSerial())
                .executeStatus(ActionExecuteStatus.FAILED.name())
                .resultJson(JSON.toJSONString(eventDecisionReq.getDetail()))
                .callbackAt(new Date())
                .build();

        if (Objects.nonNull(actionExecuteRecord.getId())) {
            actionExecuteRepository.updateById(updateRecord);
        }

        eventDecisionService.triggerEvent(eventDecisionReq);
        return eventDecisionReq;
    }


    /**
     * 处理动作触发失败
     *
     * @param actionExecuteRecord 动作执行记录
     * @param detail              失败对象
     */
    public EventDecisionReq handleExecuteActionFail(ActionExecuteRecord actionExecuteRecord, Object detail) {
        if (Objects.isNull(actionExecuteRecord)) {
            return null;
        }
        EventDecisionReq eventDecisionReq = AiDecisionActionConvert.convertFailActionEventDecision(actionExecuteRecord, detail);

        ActionExecuteRecord updateRecord = ActionExecuteRecord.builder()
                .id(actionExecuteRecord.getId())
                .bizSerial(actionExecuteRecord.getBizSerial())
                .executeStatus(ActionExecuteStatus.FAILED.name())
                .resultJson(JSON.toJSONString(eventDecisionReq.getDetail()))
                .callbackAt(new Date())
                .build();

        if (Objects.nonNull(actionExecuteRecord.getId())) {
            actionExecuteRepository.updateById(updateRecord);
        }

        eventDecisionService.triggerEvent(eventDecisionReq);
        return eventDecisionReq;
    }


    /**
     * 处理动作触发成功
     *
     * @param actionExecuteRecord 动作执行记录
     * @param detail              附加详情
     */
    public EventDecisionReq handleExecuteActionSuccess(ActionExecuteRecord actionExecuteRecord, Object detail) {
        if (Objects.isNull(actionExecuteRecord)) {
            return null;
        }

        EventDecisionReq eventDecisionReq = AiDecisionActionConvert.convertSuccessActionEventDecision(actionExecuteRecord, detail);

        //成功更新 ActionExecuteRecord
        ActionExecuteRecord updateRecord = ActionExecuteRecord.builder()
                .id(actionExecuteRecord.getId())
                .bizSerial(actionExecuteRecord.getBizSerial())
                .executeStatus(ActionExecuteStatus.SUCCESS.name())
                .resultJson(JSON.toJSONString(detail))
                .callbackAt(new Date())
                .build();
        if (Objects.nonNull(updateRecord.getId())) {
            actionExecuteRepository.updateById(updateRecord);
        }

        eventDecisionService.triggerEvent(eventDecisionReq);

        return eventDecisionReq;

    }

    /**
     * 处理事件执行失败
     *
     * @param eventExecuteRecord 事件执行记录
     * @param failReason         失败原因
     */
    public void handleExecuteEventFail(EventExecuteRecord eventExecuteRecord, String failReason) {
        if (Objects.isNull(eventExecuteRecord)) {
            return;
        }
        EventDecisionReq eventDecisionReq = AiDecisionActionConvert.convertFailEventDecision(eventExecuteRecord, failReason);

        EventExecuteRecord updateRecord = EventExecuteRecord.builder()
                .id(eventExecuteRecord.getId())
                .executeStatus(EventExecuteStatus.FAILED.name())
                .customerNo(StringUtils.defaultString(eventExecuteRecord.getCustomerNo()))
                .resultJson(JSON.toJSONString(eventDecisionReq))
                .build();
        if (Objects.nonNull(eventExecuteRecord.getId())) {
            eventExecuteRepository.updateById(updateRecord);
        }
        eventDecisionService.triggerEvent(eventDecisionReq);
    }

    /**
     * 处理事件执行成功
     *
     * @param eventExecuteRecord 事件执行记录
     * @param detail             附加详情
     */
    public void handleExecuteEventSuccess(EventExecuteRecord eventExecuteRecord, Object detail) {
        if (Objects.isNull(eventExecuteRecord)) {
            return;
        }
        EventDecisionReq eventDecisionReq = AiDecisionActionConvert.convertSuccessEventDecision(eventExecuteRecord, detail);

        EventExecuteRecord updateRecord = EventExecuteRecord.builder()
                .id(eventExecuteRecord.getId())
                .executeStatus(EventExecuteStatus.SUCCESS.name())
                .customerNo(StringUtils.defaultString(eventExecuteRecord.getCustomerNo()))
                .resultJson(JSON.toJSONString(eventDecisionReq))
                .build();

        if (Objects.nonNull(updateRecord.getId())) {
            eventExecuteRepository.updateById(updateRecord);
        }
        eventDecisionService.triggerEvent(eventDecisionReq);

    }


    /**
     * 动作结果事件更新失败的事件
     *
     * @param eventExecuteRecord  eventExecuteRecord
     * @param actionExecuteRecord actionExecuteRecord
     * @param failReason          failReason
     */
    public void handleActionFailEventRecord(EventExecuteRecord eventExecuteRecord, ActionExecuteRecord actionExecuteRecord, String failReason) {

        //更新动作表并且使用动作TYPE 去调用 on_event
        EventDecisionReq eventDecisionReq = this.handleExecuteActionFail(actionExecuteRecord, "ai外呼记录不存在");

        EventExecuteRecord updateRecord = EventExecuteRecord.builder()
                .id(eventExecuteRecord.getId())
                .uid(eventExecuteRecord.getUid())
                .executeStatus(EventExecuteStatus.FAILED.name())
                .customerNo(StringUtils.defaultString(eventExecuteRecord.getCustomerNo()))
                .resultJson(JSON.toJSONString(eventDecisionReq))
                .build();
        if (Objects.nonNull(eventExecuteRecord.getId())) {
            eventExecuteRepository.updateById(updateRecord);
        }
    }


    /**
     * 动作结果事件更新成功的事件
     *
     * @param eventExecuteRecord  eventExecuteRecord
     * @param actionExecuteRecord actionExecuteRecord
     * @param detail              detail
     */
    public void handleActionSuccessEventRecord(EventExecuteRecord eventExecuteRecord, ActionExecuteRecord actionExecuteRecord, Object detail) {

        //更新动作表并且使用动作TYPE 去调用 on_event
        EventDecisionReq eventDecisionReq = this.handleExecuteActionSuccess(actionExecuteRecord, detail);

        EventExecuteRecord updateRecord = EventExecuteRecord.builder()
                .id(eventExecuteRecord.getId())
                .uid(eventExecuteRecord.getUid())
                .executeStatus(EventExecuteStatus.SUCCESS.name())
                .customerNo(StringUtils.defaultString(eventExecuteRecord.getCustomerNo()))
                .resultJson(JSON.toJSONString(eventDecisionReq))
                .build();
        if (Objects.nonNull(eventExecuteRecord.getId())) {
            eventExecuteRepository.updateById(updateRecord);
        }
    }


    /**
     * 动作结果事件更新成功的事件
     *
     * @param eventExecuteRecord  eventExecuteRecord
     * @param actionExecuteRecord actionExecuteRecord
     * @param detail              detail
     */
    public void handleActionFailEventSuccess(EventExecuteRecord eventExecuteRecord, ActionExecuteRecord actionExecuteRecord, Object detail) {

        //更新动作表并且使用动作TYPE 去调用 on_event
        EventDecisionReq eventDecisionReq = this.handleExecuteActionFail(actionExecuteRecord, detail);

        EventExecuteRecord updateRecord = EventExecuteRecord.builder()
                .id(eventExecuteRecord.getId())
                .uid(eventExecuteRecord.getUid())
                .executeStatus(EventExecuteStatus.SUCCESS.name())
                .customerNo(StringUtils.defaultString(eventExecuteRecord.getCustomerNo()))
                .resultJson(JSON.toJSONString(eventDecisionReq))
                .build();
        if (Objects.nonNull(eventExecuteRecord.getId())) {
            eventExecuteRepository.updateById(updateRecord);
        }
    }

}
