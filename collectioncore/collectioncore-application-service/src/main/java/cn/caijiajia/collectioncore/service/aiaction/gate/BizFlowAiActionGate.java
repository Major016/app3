package cn.caijiajia.collectioncore.service.aiaction.gate;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.collectioncore.common.resp.aiaction.ActionExecuteCount;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aiaction.GateResult;
import cn.caijiajia.collectioncore.domain.enums.aiaction.ActionGateType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.repository.aidecision.ActionExecuteRepository;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * ai策略动作执行经营计划前置校验
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class BizFlowAiActionGate implements AiDecisionActionGate {

    private static final String FACT_TODAY_ACTION_EXECUTE_COUNT = "todayActionExecuteCount";

    private static final String FACT_TODAY_UID_SUCCESS_COUNT = "todayUidSuccessCount";

    private static final String FACT_RESULT = "result";

    private static final String DEFAULT_GATE_RESULT = cn.caijiajia.collectioncore.domain.enums.aiaction.GateResult.PASS.name();


    @Resource
    private BizSystemTriggerService bizSystemTriggerService;

    @Resource
    private Configs configs;

    @Resource
    private ActionExecuteRepository actionExecuteRepository;


    @Override
    public GateResult handle(ActionExecuteRecord aiDecisionActionReq) {
        long start = System.currentTimeMillis();

        String bizFlowKey = configs.getAiDecisionActionConfig().getBizFlowKey();
        String result = DEFAULT_GATE_RESULT;


        if (Boolean.TRUE.equals(configs.getAiDecisionActionConfig().getBizFlowExecuteSwitch())) {
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(bizFlowKey)
                    .bizSerial(aiDecisionActionReq.getActionId())
                    .build();
            try {
                ActionExecuteCount actionExecuteCount = actionExecuteRepository.countTodayActionExecute(aiDecisionActionReq);
                Map<String, Object> facts = new HashMap<>();
                facts.put("caseId", aiDecisionActionReq.getCaseId());
                facts.put("uid", aiDecisionActionReq.getUid());
                facts.put("actionType", aiDecisionActionReq.getActionType());
                facts.put(FACT_TODAY_ACTION_EXECUTE_COUNT, actionExecuteCount.getTotalCount());
                facts.put(FACT_TODAY_UID_SUCCESS_COUNT, actionExecuteCount.getSuccessCount());
                systemPlanExecBo.setFacts(facts);

                BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo);
                result = buildGateResult(bizSystemBo);
                log.info("[BizFlowAiActionGate][handle] bizSystemBo = {}, facts = {}",
                        JSON.toJSONString(bizSystemBo), JSON.toJSONString(facts));
            } catch (Exception e) {
                log.warn("[BizFlowAiActionGate][handle] dealSystemPlanV2 exception. systemPlanExecBo={}",
                        JSON.toJSONString(systemPlanExecBo), e);
            }
        }

        long gateLatencyMs = System.currentTimeMillis() - start;

        GateResult gateResult = GateResult.builder()
                .gateSerial(aiDecisionActionReq.getActionId())
                .result(result)
                .gateLatencyMs(gateLatencyMs)
                .build();

        log.info("[BizFlowAiActionGate][handle] gateResult = {}", JSON.toJSON(gateResult));

        return gateResult;
    }

    /**
     * 经营计划正常执行完成时，从 facts.result 取准入结果。
     *
     * @param bizSystemBo 经营计划执行结果
     * @return 准入结果
     */
    private String buildGateResult(BizSystemBo bizSystemBo) {
        BizflowResp bizflowResp = Objects.nonNull(bizSystemBo) ? bizSystemBo.getBizflowResp() : null;
        if (!isBizflowExecuteSuccess(bizflowResp)) {
            return DEFAULT_GATE_RESULT;
        }
        Map<String, Object> facts = bizflowResp.getFacts();
        if (Objects.isNull(facts)) {
            return DEFAULT_GATE_RESULT;
        }
        Object result = facts.get(FACT_RESULT);
        if (Objects.isNull(result) || StringUtils.isBlank(String.valueOf(result))) {
            return DEFAULT_GATE_RESULT;
        }
        return String.valueOf(result);
    }

    /**
     * 判断经营计划是否正常执行完成。
     *
     * @param bizflowResp 经营计划响应
     * @return true-正常执行完成
     */
    private boolean isBizflowExecuteSuccess(BizflowResp bizflowResp) {
        if (Objects.isNull(bizflowResp) || Objects.isNull(bizflowResp.getResult())) {
            return false;
        }
        Object result = bizflowResp.getResult();
        return Objects.equals(result, BizFlowStatus.SUCCESS)
                || StringUtils.equalsIgnoreCase(String.valueOf(result), String.valueOf(BizFlowStatus.SUCCESS));
    }


    @Override
    public ActionGateType actionGateType() {
        return ActionGateType.BIZ_FLOW;
    }
}
