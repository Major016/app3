package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.collectioncore.domain.bo.aiaction.ManualDeductDetail;
import cn.caijiajia.collectioncore.domain.bo.aiaction.ManualDeductResultMsg;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import cn.caijiajia.collectioncore.repository.aidecision.ActionExecuteRepository;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 扣款结果事件执行器
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class DeductionResultAiDecisionEventExecutor extends AbstractAiDecisionEventExecutor {


    @Autowired
    private ActionExecuteRepository actionExecuteRepository;


    private static final String DEDUCTION_STATUS_SUCCESS = "SUCCESS";

    private static final String DEDUCTION_STATUS_FAIL = "FAIL";

    /**
     * 执行扣款结果事件的具体处理逻辑。
     *
     * @param eventExecuteRecord 事件执行记录
     * @return 事件详情
     */
    @Override
    protected void doExecute(EventExecuteRecord eventExecuteRecord) {
        ManualDeductResultMsg manualDeductResultMsg = JSON.parseObject(eventExecuteRecord.getEventJson(), ManualDeductResultMsg.class);
        if (Objects.isNull(manualDeductResultMsg)) {
            throw new CjjServerException(10001, "扣款结果内容为空");
        }

        ActionExecuteRecord actionExecuteRecord = actionExecuteRepository.queryByBizSerial(manualDeductResultMsg.getBizSerial());
        if (Objects.isNull(actionExecuteRecord)) {
            throw new CjjServerException(10001, "扣款动作记录不存在");
        }

        try {
            ManualDeductDetail manualDeductDetail = buildManualDeductDetail(manualDeductResultMsg);
            if (StringUtils.equalsIgnoreCase(DEDUCTION_STATUS_SUCCESS, manualDeductResultMsg.getDeductStatus())) {
                aiDecisionOnEventService.handleActionSuccessEventRecord(eventExecuteRecord, actionExecuteRecord, manualDeductDetail);
                return;
            }

            aiDecisionOnEventService.handleActionFailEventSuccess(eventExecuteRecord, actionExecuteRecord, manualDeductDetail);
        } catch (CjjServerException | CjjClientException e) {
            log.warn("[DeductionResultAiDecisionEventExecutor][doExecute] CjjServerException or CjjClientException", e);
            aiDecisionOnEventService.handleActionFailEventRecord(eventExecuteRecord, actionExecuteRecord, e.getMessage());
        } catch (Exception e) {
            log.warn("[DeductionResultAiDecisionEventExecutor][doExecute] Exception eventExecuteRecord = {}", JSON.toJSONString(eventExecuteRecord), e);
            aiDecisionOnEventService.handleActionFailEventRecord(eventExecuteRecord, actionExecuteRecord, "ai外呼动作失败");
        }
    }

    /**
     * 组装扣款动作回调详情。
     *
     * @param manualDeductResultMsg manualDeductResultMsg
     * @return ManualDeductDetail
     */
    private ManualDeductDetail buildManualDeductDetail(ManualDeductResultMsg manualDeductResultMsg) {
        ManualDeductDetail.ManualDeductDetailBuilder builder = ManualDeductDetail.builder()
                .deductDate(Objects.isNull(manualDeductResultMsg.getDeductDate())
                        ? null
                        : DateUtil.convertDateToStr(manualDeductResultMsg.getDeductDate(), DateUtil.DATETIME_FORMAT))
                .deductStatus(manualDeductResultMsg.getDeductStatus());

        if (StringUtils.equalsIgnoreCase(DEDUCTION_STATUS_SUCCESS, manualDeductResultMsg.getDeductStatus())) {
            builder.deductAmount(manualDeductResultMsg.getDeductAmount());
        }

        if (StringUtils.equalsIgnoreCase(DEDUCTION_STATUS_FAIL, manualDeductResultMsg.getDeductStatus())) {
            builder.failReason("扣款失败");
        }
        return builder.build();
    }


    /**
     * 事件类型。
     *
     * @return 事件类型
     */
    @Override
    public String eventType() {
        return AiDecisionEventType.DEDUCTION_RESULT.getCode();
    }
}
