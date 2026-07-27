package cn.caijiajia.collectioncore.listener.aiaction;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionBatchQueryReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionBatchQueryResp;
import cn.caijiajia.accountingoperation.feignclient.ManualDeductFeignClient;
import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aiaction.ManualDeductResultMsg;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.producer.aiaction.AiDecisionActionProducer;
import cn.caijiajia.collectioncore.service.aiaction.AiDecisionEventService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * DeductionResultListener
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class DeductionResultListener {


    @Resource
    private ManualDeductFeignClient manualDeductFeignClient;


    @Resource
    private AiDecisionActionProducer aiDecisionActionProducer;

    @Resource
    private AiDecisionEventService aiDecisionEventService;

    @Resource
    private Configs configs;


    /**
     * deductionResultHandle
     *
     * @param resultMsg resultMsg
     */
    public void deductionResultHandle(@Payload ManualDeductResultMsg resultMsg) {
        if (Objects.isNull(resultMsg) || StringUtils.isBlank(resultMsg.getBizSerial())) {
            log.warn("[DeductionResultListener][deductionResultHandle] resultMsg is null");
            return;
        }

        ManualDeductionBatchQueryResp response = manualDeductionBatchQuery(resultMsg);
        if (Objects.isNull(response)) {
            log.warn("[DeductionResultListener][deductionResultHandle] manualDeductionBatchQuery response is null. resultMsg={}",
                    JSON.toJSONString(resultMsg));
            resendDeductionResultMsg(resultMsg);
            return;
        }

        log.info("[DeductionResultListener][deductionResultHandle] manualDeductionBatchQuery response={}",
                JSON.toJSONString(response));
        if (!hasDeductionResult(response)) {
            resendDeductionResultMsg(resultMsg);
            return;
        }

        resultMsg.setDeductStatus(buildDeductStatus(response));
        aiDecisionEventService.eventExecute(buildDeductionResultEventMessage(resultMsg));
    }


    /**
     * 查询批量手动扣款结果。
     *
     * @param resultMsg resultMsg
     * @return ManualDeductionBatchQueryResp
     */
    private ManualDeductionBatchQueryResp manualDeductionBatchQuery(ManualDeductResultMsg resultMsg) {
        try {
            //内部员工测试
            Map<String, Map<String, String>> aiInternalStaffVariate = configs.getAiInternalStaffVariate();

            if (aiInternalStaffVariate.containsKey(resultMsg.getUid())) {
                ManualDeductionBatchQueryResp resp = new ManualDeductionBatchQueryResp();
                resp.setBizDate(resultMsg.getDeductDate());
                resp.setBizSerial(resultMsg.getBizSerial());
                resp.setOperatorId(resultMsg.getOperatorId());

                // 获取扣款结果标识 1 成功 0 失败
                String deductionResult = Optional.ofNullable(aiInternalStaffVariate.get(resultMsg.getUid()))
                        .map(uidParams -> uidParams.get("deductionResult")).orElse(NumberUtils.INTEGER_ONE.toString());

                ManualDeductionBatchQueryResp.StatisticInfo statisticInfo = getStatisticInfo(deductionResult);
                resp.setStatisticInfo(statisticInfo);
                return resp;
            }

            ManualDeductionBatchQueryReq request = ManualDeductionBatchQueryReq.builder()
                    .bizSerial(resultMsg.getBizSerial())
                    .bizDate(resultMsg.getDeductDate())
                    .operatorId(resultMsg.getOperatorId())
                    .build();
            return manualDeductFeignClient.manualDeductionBatchQuery(request);
        } catch (Exception e) {
            log.error("[DeductionResultListener][manualDeductionBatchQuery] resultMsg={}", JSON.toJSONString(resultMsg), e);
        }
        return null;
    }


    /**
     * 获取内部员工 mock结果
     *
     * @param deductionResult deductionResult
     * @return StatisticInfo
     */
    private ManualDeductionBatchQueryResp.StatisticInfo getStatisticInfo(String deductionResult) {
        ManualDeductionBatchQueryResp.StatisticInfo statisticInfo;
        if (NumberUtils.INTEGER_ONE.toString().equals(deductionResult)) {
            statisticInfo = new ManualDeductionBatchQueryResp.StatisticInfo();
            statisticInfo.setSuccessNum(NumberUtils.INTEGER_ONE);
            statisticInfo.setFailureNum(NumberUtils.INTEGER_ZERO);
            statisticInfo.setUnSubmitNum(NumberUtils.INTEGER_ZERO);
        } else {
            statisticInfo = new ManualDeductionBatchQueryResp.StatisticInfo();
            statisticInfo.setSuccessNum(NumberUtils.INTEGER_ZERO);
            statisticInfo.setFailureNum(NumberUtils.INTEGER_ONE);
            statisticInfo.setUnSubmitNum(NumberUtils.INTEGER_ZERO);
        }
        return statisticInfo;
    }

    /**
     * 是否已经产生扣款结果。
     *
     * @param response response
     * @return true-已有成功或失败结果
     */
    private boolean hasDeductionResult(ManualDeductionBatchQueryResp response) {
        ManualDeductionBatchQueryResp.StatisticInfo statisticInfo = response.getStatisticInfo();
        if (Objects.isNull(statisticInfo)) {
            return false;
        }
        return defaultZero(statisticInfo.getSuccessNum()) >= 1
                || defaultZero(statisticInfo.getFailureNum()) >= 1;
    }

    /**
     * 继续发送延迟消息循环查询扣款结果。
     *
     * @param resultMsg resultMsg
     */
    private void resendDeductionResultMsg(ManualDeductResultMsg resultMsg) {
        log.info("[DeductionResultListener][resendDeductionResultMsg] resultMsg={}", JSON.toJSONString(resultMsg));
        aiDecisionActionProducer.sendAiActionDeduction(resultMsg);
    }

    /**
     * 组装扣款结果事件消息。
     *
     * @param resultMsg resultMsg
     * @return EventMessage
     */
    private EventMessage buildDeductionResultEventMessage(ManualDeductResultMsg resultMsg) {
        JSONObject eventMsgJsonObj = JSON.parseObject(JSON.toJSONString(resultMsg));
        return EventMessage.builder()
                .eventSourceSys("collectioncore")
                .eventCode(AiDecisionEventType.DEDUCTION_RESULT.getCode())
                .eventTrackId(UUID.randomUUID().toString().toLowerCase())
                .eventSubject("uid")
                .eventSubjectId(resultMsg.getUid())
                .eventTime(System.currentTimeMillis())
                .message(eventMsgJsonObj)
                .convertedMessage(eventMsgJsonObj)
                .eventPublishTime(System.currentTimeMillis())
                .eventReceivedTime(System.currentTimeMillis())
                .eventSentTime(System.currentTimeMillis())
                .build();
    }

    /**
     * 构建扣款终态。
     *
     * @param response response
     * @return SUCCESS/FAIL
     */
    private String buildDeductStatus(ManualDeductionBatchQueryResp response) {
        ManualDeductionBatchQueryResp.StatisticInfo statisticInfo = response.getStatisticInfo();
        if (defaultZero(statisticInfo.getSuccessNum()) >= 1) {
            return "SUCCESS";
        }
        return "FAIL";
    }

    /**
     * 空值按 0 处理。
     *
     * @param value value
     * @return int
     */
    private int defaultZero(Integer value) {
        return Objects.isNull(value) ? 0 : value;
    }

}
