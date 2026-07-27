package cn.caijiajia.collectioncore.service.aiaction;

import cn.caijiajia.collectioncore.common.req.aiaction.AiDecisionActionReq;
import cn.caijiajia.collectioncore.config.configuration.AiDecisionActionConfig;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.constants.CollectioncoreConstants;
import cn.caijiajia.collectioncore.domain.enums.aiaction.ActionExecuteStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.producer.aiaction.AiDecisionActionProducer;
import cn.caijiajia.collectioncore.repository.aidecision.ActionExecuteRepository;
import cn.caijiajia.collectioncore.util.ValidatorUtil;
import cn.caijiajia.kafka.api.Msg;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

/**
 * ai决策动作执行服务
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class AiDecisionActionService {


    @Autowired
    private ActionExecuteRepository actionExecuteRepository;

    @Autowired
    private Configs configs;

    @Autowired
    private AiDecisionActionProducer aiDecisionActionProducer;


    @Resource(name = "aiDecisionActionExecuteExecutor")
    private ThreadPoolTaskExecutor aiDecisionActionExecuteExecutor;


    @Autowired
    private AiDecisionOnEventService aiDecisionOnEventService;


    /**
     * 执行ai策略动作(异步)
     *
     * @param aiDecisionActionReq ai策略动作执行请求参数
     * @return boolean
     */
    public boolean executeAction(AiDecisionActionReq aiDecisionActionReq) {
        try {
            aiDecisionActionExecuteExecutor.execute(() -> this.doExecuteAction(aiDecisionActionReq));
            return true;
        } catch (Exception ex) {
            log.error("[AiDecisionActionService][executeAction] submit async task exception. req = {} ",
                    JSON.toJSONString(aiDecisionActionReq), ex);
            return false;
        }
    }

    /**
     * 内部验证开关开启时，仅允许 ai_internal_staff_variate 中配置的 uid 执行动作。
     *
     * @param aiDecisionActionReq ai策略动作执行请求参数
     * @return true-忽略不执行
     */
    private boolean isBlockedByInternalStaffValidate(AiDecisionActionReq aiDecisionActionReq) {
        AiDecisionActionConfig aiDecisionActionConfig = configs.getAiDecisionActionConfig();
        if (Objects.isNull(aiDecisionActionConfig)
                || !Boolean.TRUE.equals(aiDecisionActionConfig.getInternalStaffValidateSwitch())) {
            return false;
        }
        if (Objects.isNull(aiDecisionActionReq) || StringUtils.isBlank(aiDecisionActionReq.getUid())) {
            return true;
        }
        Map<String, Map<String, String>> aiInternalStaffVariate = configs.getAiInternalStaffVariate();
        return Objects.isNull(aiInternalStaffVariate) || !aiInternalStaffVariate.containsKey(aiDecisionActionReq.getUid());
    }


    /**
     * 执行ai策略动作
     *
     * @param aiDecisionActionReq ai策略动作执行请求参数
     */
    private void doExecuteAction(AiDecisionActionReq aiDecisionActionReq) {
        ActionExecuteRecord actionExecuteRecord = null;
        try {
            JSONObject paramsJson = ObjectUtils.defaultIfNull(aiDecisionActionReq.getParamsJson(), new JSONObject());

            //填充默认的ruleCode
            String ruleCode = paramsJson.getString(CollectioncoreConstants.RULE_CODE);
            if (StringUtils.isBlank(ruleCode)) {
                paramsJson.put(CollectioncoreConstants.RULE_CODE, configs.getAiDecisionActionConfig().getDefaultRuleCode());
            }

            boolean internalStaffValidateBlocked = isBlockedByInternalStaffValidate(aiDecisionActionReq);

            //为了保证有记录，先插入 在校验
            actionExecuteRecord = ActionExecuteRecord.builder()
                    .actionId(aiDecisionActionReq.getActionId())
                    .executionId(aiDecisionActionReq.getExecutionId())
                    .caseId(aiDecisionActionReq.getCaseId())
                    .uid(aiDecisionActionReq.getUid())
                    .scheduleDate(aiDecisionActionReq.getScheduleDate())
                    .actionType(aiDecisionActionReq.getActionType())
                    .paramsJson(paramsJson.toJSONString())
                    .isFallback(ObjectUtils.defaultIfNull(aiDecisionActionReq.getIsFallback(), NumberUtils.INTEGER_ONE).byteValue())
                    .executeStatus(internalStaffValidateBlocked ? ActionExecuteStatus.IGNORE.name() : ActionExecuteStatus.PENDING.name())
                    .build();

            actionExecuteRepository.insert(actionExecuteRecord);

            if (internalStaffValidateBlocked) {
                log.info("[AiDecisionActionService][doExecuteAction] internal staff validate ignored. actionExecuteRecord = {} ",
                        JSON.toJSONString(actionExecuteRecord));
                return;
            }

            //参数校验
            ValidatorUtil.validate(aiDecisionActionReq);

            // 动作分发
            this.actionDispatcher(actionExecuteRecord);
        } catch (CjjServerException | CjjClientException e) {
            log.warn("[AiDecisionActionService][executeAction] CjjException. req = {} ", JSON.toJSONString(actionExecuteRecord), e);
            aiDecisionOnEventService.handleExecuteActionFail(actionExecuteRecord, e.getMessage());
        } catch (Exception ex) {
            log.error("[AiDecisionActionService][executeAction] Exception. req = {} ", JSON.toJSONString(actionExecuteRecord), ex);
            aiDecisionOnEventService.handleExecuteActionFail(actionExecuteRecord, "ai动作触发异常");
        }
    }


    /**
     * 动作分配
     *
     * @param actionExecuteRecord 执行记录
     */
    public void actionDispatcher(ActionExecuteRecord actionExecuteRecord) {
        Map<String, AiDecisionActionConfig.ActionDispatcherData> actionDispatcherDataMap = configs.getAiDecisionActionConfig().getActionDispatcherData();
        AiDecisionActionConfig.ActionDispatcherData actionDispatcherData = actionDispatcherDataMap.get(actionExecuteRecord.getActionType());
        if (Objects.isNull(actionDispatcherData)) {
            throw new CjjServerException(10001, String.format("不支持该类型动作[%s]", actionExecuteRecord.getActionType()));
        }

        Msg msg = Msg.builder()
                .topic(actionDispatcherData.getTopic())
                .value(JSON.toJSONString(actionExecuteRecord).getBytes(StandardCharsets.UTF_8))
                .build();
        aiDecisionActionProducer.sendAsync(msg, resp ->
                        actionExecuteRepository.updateExecuteStatusById(ActionExecuteStatus.DISPATCHED.name(), actionExecuteRecord.getId())
                , ex -> {
                    log.error("[AiDecisionActionService][actionDispatcher] Exception. actionExecuteRecord = {} ", JSON.toJSONString(actionExecuteRecord),ex);
                    aiDecisionOnEventService.handleExecuteActionFail(actionExecuteRecord, "ai动作分配异常");
                });


    }


}
