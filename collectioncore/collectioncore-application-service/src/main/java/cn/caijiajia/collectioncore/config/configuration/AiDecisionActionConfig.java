package cn.caijiajia.collectioncore.config.configuration;

import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ai策略动作准入网关配置
 *
 * @author yaosongbing
 **/
@Data
public class AiDecisionActionConfig {


    /**
     * 执行前置校验经营计划的key
     */
    private String bizFlowKey = "bizFlowKey";

    /**
     * 是否执行动作经营计划前置校验策略
     */
    private Boolean bizFlowExecuteSwitch = Boolean.FALSE;

    /**
     * 内部验证开关，开启后只执行 ai_internal_staff_variate 中配置的 uid。
     */
    private Boolean internalStaffValidateSwitch = Boolean.TRUE;

    /**
     * 默认的规则code
     */
    private String  defaultRuleCode = "defaultRuleCode";


    /**
     * ruleCode与模板的映射关系
     */
    private Map<String, AiCallRuleCodeTplData> aiCallRuleCode = new HashMap<>();


    /**
     * ai扣款人信息配置
     */
    private AiManualDeductionUserInfo aiDeductionUserInfo = new AiManualDeductionUserInfo();


    /**
     * 查询扣款结果的延迟时间单位: s
     */
    private Long queryDeductionResultTime = 5L;


    /**
     * 动作分发对应的配置
     */
    private Map<String, ActionDispatcherData> actionDispatcherData = ImmutableMap.of(
            ActionType.CALL_SELF.getCode(), new ActionDispatcherData("execute_action_aicall_topic"),
            ActionType.CALL_THIRD.getCode(), new ActionDispatcherData("execute_action_aicall_topic"),
            ActionType.SEND_SMS.getCode(), new ActionDispatcherData("execute_action_sms_topic"),
            ActionType.DEDUCTION.getCode(), new ActionDispatcherData("execute_action_deduct_topic")
    );


    /**
     * 因为事件里面有 动作的结果，事件的处理和动作结果的处理有点不一样，使用配置处理一下
     */
    private List<String> callbackEvents = Lists.newArrayList(AiDecisionEventType.LOGIN.getCode(),AiDecisionEventType.USR_RPY.getCode(),AiDecisionEventType.CASE_STOP.getCode());


    /**
     * 短信模板变量与特征key映射，外层key为业务维度，变量支持 ${...}、{...} 两种动参写法。
     */
    private Map<String, List<SmsTemplateVariableFeatureData>> smsTemplateVariableFeatureMapping =
            ImmutableMap.<String, List<SmsTemplateVariableFeatureData>>builder()
                    .put(TenantEnum.TENANT_DH.getCode(), Lists.newArrayList(
                            new SmsTemplateVariableFeatureData("name", "DXkhname"),
                            new SmsTemplateVariableFeatureData("amountStr", "CustomerOvdAmt"),
                            new SmsTemplateVariableFeatureData("total_loan_amount_fee", "CustomerTotalUnpaidAmount"),
                            new SmsTemplateVariableFeatureData("debt_sum_fee", "CustomerOvdAmt"),
                            new SmsTemplateVariableFeatureData("dpd", "CustomerOvdDay"),
                            new SmsTemplateVariableFeatureData("currentScheduleTotalAmount", "CustomerOvdAmt")))
                    .build();


    /**
     * ActionDispatcherData
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ActionDispatcherData {

        /**
         * 发送的topic
         */
        private String topic;
    }


    /**
     * SmsTemplateVariableFeatureData
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SmsTemplateVariableFeatureData {

        /**
         * 模板参数key
         */
        private String paramKey;

        /**
         * 参数配置里面的key
         */
        private String tempParamsKey;
    }

    /**
     * AiCallRuleCodeTplData
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AiCallRuleCodeTplData {

        /**
         * 本人模板code
         */
        private String brTemplateCode;


        /**
         * 三方模板code
         */
        private String sfTemplateCode;


    }

    /**
     * AiManualDeductionUserInfo
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AiManualDeductionUserInfo {

        /**
         * 操作人id
         */
        private String operatorId = "XXX";


        /**
         * 操作人姓名
         */
        private String operatorName = "AI坐席";

    }

}
