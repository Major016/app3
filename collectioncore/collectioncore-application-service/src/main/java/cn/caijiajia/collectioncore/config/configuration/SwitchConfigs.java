package cn.caijiajia.collectioncore.config.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;
/**
 * 开关配置
 * @author wdy
 * @date 2022-07-27
 */
@SwitchConf
@Getter
public class SwitchConfigs {

    /**
     * workphone上传完录音发送mq开关
     */
    @SwitchElement(name = "collectioncore_quality_workphone_switch")
    private Boolean workPhoneSwitch = Boolean.FALSE;

    /**
     * 短信归并发送mq开关
     */
    @SwitchElement(name = "collectioncore_merge_sms_switch")
    private Boolean merseSmsSwitch = Boolean.FALSE;

    /**
     * 微信归并发送mq开关
     */
    @SwitchElement(name = "collectioncore_merge_wechat_switch")
    private Boolean merseWeChatSwitch = Boolean.FALSE;

    /**
     * 实时AI录音发送mq开关
     */
    @SwitchElement(name = "collectioncore_airecord_switch")
    private Boolean aiRecordSwitch = Boolean.FALSE;

    /**
     * 实时奥创录音发送mq开关
     */
    @SwitchElement(name = "collectioncore_aochuang_record_switch")
    private Boolean aoChuangRecordSwitch = Boolean.FALSE;

    /**
     * Ai回调发送MQ开关
     */
    @SwitchElement(name = "collectioncore_ai_callback_switch")
    private Boolean aiCallbackSwitch = Boolean.FALSE;

    /**
     * 小脑回调是否真正执行动作开关，默认开启保持原有行为
     */
    @SwitchElement(name = "ai_decision_callback_execute_action_switch")
    private Boolean aiDecisionCallbackExecuteActionSwitch = Boolean.FALSE;


    /**
     * 小脑回调是否真正执行动作开关，默认开启保持原有行为
     */
    @SwitchElement(name = "ai_decision_callback_execute_event_switch")
    private Boolean aiDecisionCallbackExecuteEventSwitch = Boolean.FALSE;

    /**
     * ai外呼模板参数获取调用魔方sdk新方法开关；REQ-28606
     */
    @SwitchElement(name = "ai_call_param_sdk_switch")
    private Boolean aiCallParamSdkSwitch = Boolean.FALSE;
    /**
     * 贷后AI外呼动作流量/send/V2  -》 /send/V3 迁移开关
     */
    @SwitchElement(name = "dhAiCall_V2ToV3_Switch")
    private Boolean dhAiCallV2ToV3Switch = Boolean.FALSE;

    /**
     * ai外呼输入项开关
     */
    @SwitchElement(name = "ai_call_input_switch")
    private Boolean aiCallInputSwitch = Boolean.FALSE;

    @SwitchElement(name = "ai_call_today_input_switch")
    private Boolean aiCallTodayInputSwitch = Boolean.FALSE;


    /**
     * 捷通ai音色开关
     */
    @SwitchElement(name = "ai_timbre_switch")
    private Integer aiTimbreSwitch = 1;


    /**
     * 贷后asr完成发送mq 开关
     */
    @SwitchElement(name = "asr_completed_switch")
    private Boolean asr_completed_switch = Boolean.FALSE;
    /**
     * 质检结果信息MQ,质检一期违规项bpm审核结果完成通知交换机(贷后考试场景) 开关
     */
    @SwitchElement(name = "quality_violation_result_mq_switch")
    private Boolean quality_violation_result_mq_switch = Boolean.FALSE;

    /**
     * workphone上传完录音发送mq开关
     */
    @SwitchElement(name = "collectioncore_dx_workphone_change_event_switch")
    private Boolean dxWorkPhoneChangeEventSwitch = Boolean.TRUE;
}
