package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.collectioncore.common.req.AiCallSendRequestV2;
import cn.caijiajia.collectioncore.config.configuration.AiDecisionActionConfig;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aiaction.ActionContactInfo;
import cn.caijiajia.collectioncore.domain.bo.aiaction.AiCallActionParams;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.producer.AiCallProducer;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 贷后AI外呼
 * @author liuxiang2640
 * @date 2024/10/09
 */
@Slf4j
@Service
public class DhAiCallService {


    @Resource
    private AiCallProducer aiCallProducer;


    @Resource
    private Configs configs;

    /**
     * 异步、流量削峰
     * @param aiCallSendReq req
     */
    public void sendV3(AiCallSendRequestV2 aiCallSendReq) {
        aiCallProducer.aiCallTaskFlowPeakShaving(aiCallSendReq, AiCallTenantEnum.DH.name());
    }


    /**
     * 大小脑策略ai外呼动作
     *
     * @param actionExecuteRecord 动作参数
     * @param actionContactInfo 外呼对象参数
     */
    public void aiDecisionActionSend(ActionExecuteRecord actionExecuteRecord, ActionContactInfo actionContactInfo) {
        AiCallActionParams aiCallActionParams = JSON.parseObject(actionExecuteRecord.getParamsJson(), AiCallActionParams.class);
        if (Objects.isNull(aiCallActionParams) || StringUtils.isBlank(aiCallActionParams.getRuleCode())) {
            throw new CjjServerException(10001, "外呼参数为空或规则码为空");
        }

        Map<String, AiDecisionActionConfig.AiCallRuleCodeTplData> aiCallRuleCode = Optional.ofNullable(configs.getAiDecisionActionConfig().getAiCallRuleCode())
                .orElseGet(HashMap::new);

        AiDecisionActionConfig.AiCallRuleCodeTplData aiCallRuleCodeTplData = aiCallRuleCode.get(aiCallActionParams.getRuleCode());

        if (Objects.isNull(aiCallRuleCodeTplData)) {
            throw new CjjServerException(10001, "外呼模板在[collectioncore_ai_action_config#aiCallRuleCode]中未配置");
        }

        //默认本人模板
        String templateCode = aiCallRuleCodeTplData.getBrTemplateCode();

        //如果关系不是本人 切为三方模板
        if (!ContactRelationEnum.USER_RELATION_SELF.getDesc().equalsIgnoreCase(actionContactInfo.getRelation())) {
            templateCode = aiCallRuleCodeTplData.getSfTemplateCode();
        }

        AiCallSendRequestV2 sendRequestV2 = AiCallSendRequestV2.builder()
                .uid(actionContactInfo.getUid())
                .caseNumber(actionExecuteRecord.getCaseId())
                .bizSerial(actionExecuteRecord.getBizSerial())
                .actionSerial(actionExecuteRecord.getBizSerial())
                .templateCode(templateCode)
                .taskId(actionExecuteRecord.getId().toString())
                .phoneNumber(actionContactInfo.getMobile())
                .aiDecision(Boolean.TRUE)
                .build();

        aiCallProducer.aiCallTaskFlowPeakShaving(sendRequestV2, AiCallTenantEnum.DH.name());

    }



}
