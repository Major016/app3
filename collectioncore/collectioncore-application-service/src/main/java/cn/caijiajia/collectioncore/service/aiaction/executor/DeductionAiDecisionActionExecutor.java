package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionBatchReqV2;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionBatchResp;
import cn.caijiajia.accountingoperation.feignclient.ManualDeductFeignClient;
import cn.caijiajia.collectioncore.config.configuration.AiDecisionActionConfig;
import cn.caijiajia.collectioncore.domain.bo.aiaction.ManualDeductActionParams;
import cn.caijiajia.collectioncore.domain.bo.aiaction.ManualDeductResultMsg;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.producer.aiaction.AiDecisionActionProducer;
import cn.caijiajia.collectioncore.util.PriceFormatUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 发起代扣动作执行器
 *
 * @author yaosongbing
 **/
@Service
public class DeductionAiDecisionActionExecutor extends AbstractAiDecisionActionExecutor {

    @Resource
    private ManualDeductFeignClient manualDeductFeignClient;

    @Resource
    private AiDecisionActionProducer aiDecisionActionProducer;


    private static final String SUCCESS_CODE = "200";



    /**
     * 执行代扣动作的具体处理逻辑。
     *
     * @param actionExecuteRecord 动作执行记录
     */
    @Override
    protected void doExecute(ActionExecuteRecord actionExecuteRecord) {
        ManualDeductActionParams manualDeductActionParams = JSON.parseObject(actionExecuteRecord.getParamsJson(), ManualDeductActionParams.class);

        if (Objects.isNull(manualDeductActionParams)) {
            throw new CjjServerException(10001, "扣款参数为空");
        }
        //设置扣款任务流水
        actionExecuteRecord.setBizSerial(UUID.randomUUID().toString().toLowerCase());

        //扣款
        ManualDeductionBatchResp resp = this.batchManualDeduct(actionExecuteRecord, manualDeductActionParams);

        if (Objects.isNull(resp)) {
            throw new CjjServerException(10001, "扣款任务返回信息为空");
        }

        if (SUCCESS_CODE.equalsIgnoreCase(resp.getCode())) {
            AiDecisionActionConfig.AiManualDeductionUserInfo aiDeductionUserInfo = configs.getAiDecisionActionConfig().getAiDeductionUserInfo();

            //更新 bizSerial
            super.updateActionBizSerial(actionExecuteRecord);
            //发送查询延迟消息
            aiDecisionActionProducer.sendAiActionDeduction(ManualDeductResultMsg.builder()
                    .uid(actionExecuteRecord.getUid())
                    .bizSerial(resp.getBizSerial())
                    .deductDate(new Date())
                    .deductAmount(manualDeductActionParams.getAmount())
                    .operatorId(aiDeductionUserInfo.getOperatorId())
                    .delayMillis(ObjectUtils.defaultIfNull(configs.getAiDecisionActionConfig().getQueryDeductionResultTime(), 5L) * 1000)
                    .build());
            return;
        }
        //失败
        aiDecisionOnEventService.handleExecuteActionFail(actionExecuteRecord, StringUtils.defaultString(resp.getRespMsg()));
    }

    /**
     * 判断是否支持代扣动作。
     *
     * @param actionType 动作类型
     * @return true-支持
     */
    @Override
    public boolean supports(ActionType actionType) {
        return ActionType.DEDUCTION.equals(actionType);
    }


    /**
     * batchManualDeduct
     *
     * @param actionExecuteRecord      actionExecuteRecord
     * @param manualDeductActionParams manualDeductActionParams
     * @return ManualDeductionBatchResp
     */
    private ManualDeductionBatchResp batchManualDeduct(ActionExecuteRecord actionExecuteRecord, ManualDeductActionParams manualDeductActionParams) {
        //内部员工测试
        Map<String, Map<String, String>> aiInternalStaffVariate = configs.getAiInternalStaffVariate();
        if (aiInternalStaffVariate.containsKey(actionExecuteRecord.getUid())) {
            return ManualDeductionBatchResp.builder()
                    .respMsg("扣款任务提交成功")
                    .code(SUCCESS_CODE)
                    .bizSerial(actionExecuteRecord.getBizSerial())
                    .build();
        }

        Integer deductAmount = PriceFormatUtils.getIntegerFormatValue(manualDeductActionParams.getAmount());
        AiDecisionActionConfig.AiManualDeductionUserInfo aiDeductionUserInfo = configs.getAiDecisionActionConfig().getAiDeductionUserInfo();

        // 组装全量扣款单项
        ManualDeductionBatchReqV2 manualDeductionBatchReqV2 = this.buildManualDeductionBatchReq(actionExecuteRecord, Lists.newArrayList(actionExecuteRecord.getUid()),
                deductAmount, aiDeductionUserInfo.getOperatorId(), aiDeductionUserInfo.getOperatorName());
        // 组装全量扣款请求
        return manualDeductFeignClient.batchManualDeductV2(manualDeductionBatchReqV2);

    }


    /**
     * buildManualDeductionBatchReq
     * @param actionExecuteRecord actionExecuteRecord
     * @param uidList uidList
     * @param deductAmount deductAmount
     * @param operatorId operatorId
     * @param operatorName operatorName
     * @return ManualDeductionBatchReqV2
     */
    private ManualDeductionBatchReqV2 buildManualDeductionBatchReq(ActionExecuteRecord actionExecuteRecord, List<String> uidList, Integer deductAmount, String operatorId, String operatorName) {
        List<ManualDeductionBatchReqV2.ManualDeductionBatchItem> manualDeductionBatchItemList = uidList.stream().map(uid -> {
            ManualDeductionBatchReqV2.ManualDeductionBatchItem item = new ManualDeductionBatchReqV2.ManualDeductionBatchItem();
            item.setUid(uid);
            item.setDeductAmount(deductAmount);
            return item;
        }).collect(Collectors.toList());

        ManualDeductionBatchReqV2 manualDeductionBatchReqV2 = new ManualDeductionBatchReqV2();
        manualDeductionBatchReqV2.setBizSerial(actionExecuteRecord.getBizSerial());
        manualDeductionBatchReqV2.setDeductItems(manualDeductionBatchItemList);
        manualDeductionBatchReqV2.setOperatorId(operatorId);
        manualDeductionBatchReqV2.setExtraOperator(operatorName);
        return manualDeductionBatchReqV2;
    }
}
