package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.collectioncore.config.configuration.AiDecisionActionConfig;
import cn.caijiajia.collectioncore.domain.bo.ParamExecuteContext;
import cn.caijiajia.collectioncore.domain.bo.aiaction.ActionContactInfo;
import cn.caijiajia.collectioncore.domain.bo.aiaction.SmsActionParams;
import cn.caijiajia.collectioncore.domain.bo.aiaction.SmsDetail;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.messageengine.client.MessageClient;
import cn.caijiajia.messageengine.client.param.SmsTemplateMessageParam;
import cn.caijiajia.messageengine.common.enums.MessageBizTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant.D_999;

/**
 * 发送催收短信动作执行器
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class SendSmsAiDecisionActionExecutor extends AbstractAiDecisionActionExecutor {

    @Resource
    private MessageClient messageClient;

    @Autowired
    private CollectionCoreService collectionCoreService;


    /**
     * 执行短信动作的具体处理逻辑。
     *
     * @param actionExecuteRecord 动作执行记录
     */
    @Override
    protected void doExecute(ActionExecuteRecord actionExecuteRecord) {
        SmsActionParams smsActionParams = JSON.parseObject(actionExecuteRecord.getParamsJson(), SmsActionParams.class);

        if (Objects.isNull(smsActionParams) || StringUtils.isBlank(smsActionParams.getTemplateId())) {
            throw new CjjServerException(10001,"短信模板code为空");
        }

        ActionContactInfo actionContactInfo = super.queryActionContactInfo(actionExecuteRecord.getUid(), smsActionParams.getTarget());
        if (Objects.isNull(actionContactInfo)) {
            throw new CjjServerException(10001,"发送短信对象为空");
        }

        String bizSerial = UUID.randomUUID().toString().toLowerCase();
        actionExecuteRecord.setBizSerial(bizSerial);

        SmsTemplateMessageParam param = new SmsTemplateMessageParam();
        param.setUid(actionContactInfo.getUid());
        param.setMobile(actionContactInfo.getMobile());
        param.setTemplateCode(smsActionParams.getTemplateId());
        param.setTransSerial(UUID.randomUUID().toString().toLowerCase());
        param.setBizSerial(bizSerial);
        param.setBizType(MessageBizTypeEnum.COMMON.getCode());
        param.setProperties(this.getSmsProperties(actionExecuteRecord, actionContactInfo));
        messageClient.sendSmsToMobile(actionContactInfo.getMobile(), param);

        //设置调用外部id
        aiDecisionOnEventService.handleExecuteActionSuccess(actionExecuteRecord, new SmsDetail());
    }

    /**
     * 判断是否支持短信动作。
     *
     * @param actionType 动作类型
     * @return true-支持
     */
    @Override
    public boolean supports(ActionType actionType) {
        return ActionType.SEND_SMS.equals(actionType);
    }


    /**
     * getSmsProperties
     *
     * @param actionContactInfo actionContactInfo
     * @return Map<String, Object>
     */
    private Map<String, Object> getSmsProperties(ActionExecuteRecord actionExecuteRecord, ActionContactInfo actionContactInfo) {
        AiDecisionActionConfig aiDecisionActionConfig = configs.getAiDecisionActionConfig();
        List<AiDecisionActionConfig.SmsTemplateVariableFeatureData> smsTemplateVariableFeatureData = aiDecisionActionConfig.getSmsTemplateVariableFeatureMapping().get(TenantEnum.TENANT_DH.getCode());

        if (CollectionUtils.isEmpty(smsTemplateVariableFeatureData)) {
            return Collections.emptyMap();
        }

        Map<String, Object> smsProperties = new HashMap<>(smsTemplateVariableFeatureData.size());
        List<String> tempParamList = smsTemplateVariableFeatureData.stream().map(AiDecisionActionConfig.SmsTemplateVariableFeatureData::getTempParamsKey).collect(Collectors.toList());

        Map<String, String> tempParamResult = Optional.ofNullable(collectionCoreService.getParam(tempParamList, actionExecuteRecord.getBizSerial(), ParamExecuteContext.builder()
                .bizSerial(actionExecuteRecord.getBizSerial())
                .aiDecision(Boolean.TRUE)
                .uid(actionExecuteRecord.getUid())
                .mobile(actionContactInfo.getMobile())
                .build())).orElse(new HashMap<>());

        smsProperties.putAll(smsTemplateVariableFeatureData.stream().collect(Collectors.toMap(AiDecisionActionConfig.SmsTemplateVariableFeatureData::getParamKey, configFeatureData -> {
            String value = tempParamResult.getOrDefault(configFeatureData.getTempParamsKey(), StringUtils.EMPTY);
            if (D_999.equalsIgnoreCase(value)) {
                return StringUtils.EMPTY;
            }
            return value;
        }, (o, n) -> n)));

        return smsProperties;
    }


}
