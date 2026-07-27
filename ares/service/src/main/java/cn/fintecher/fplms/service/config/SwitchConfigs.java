package cn.fintecher.fplms.service.config;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

@SwitchConf
@Getter
public class SwitchConfigs {

    @SwitchElement (name = "ares_case_turn_in_time_switch")
    private Integer caseTurnInTimeSwitch=0;

    @SwitchElement (name = "ares_call_assist_switch")
    private Integer caseAssistSwitch=0;

    @SwitchElement (name = "ares_call_assist_circuit_switch")
    private Integer circuitSwitch=0;

    @SwitchElement (name = "ares_predict_call_case_switch")
    private Integer caseSwitch=1;

    @SwitchElement (name = "ares_workPhone_call_assist_switch")
    private Integer workPhoneAssistSwitch=0;

    @SwitchElement (name = "ares_outFile_phone_hide")
    private Integer aresOutFilePhoneHide=0;

    @SwitchElement (name = "ares_qi_message_switch")
    private Integer aresQIMessageSwitch=0;

    @SwitchElement (name = "ares_case_import_split_job_switch")
    private Integer aresCaseImportSplitJobSwitch=0;

    @SwitchElement (name = "ares_list_switch")
    private Integer aresListSwitch=0;

    @SwitchElement (name = "ares_phone_auth_control")
    private Integer aresPhoneAuthControl=0;

    @SwitchElement (name = "ares_phone_sort_switch")
    private Integer aresPhoneSortSwitch = 0;

    /**
     * ai转人工停催开关
     */
    @SwitchElement (name = "ares_ai_transfer_stopCall_switch")
    public Integer aresAiTransferStopCallSwitch= 0;

    @SwitchElement (name = "ares_send_message_switch")
    public Integer aresSendMessageSwitch= 0;

    @SwitchElement (name = "ares_record_message_switch")
    private Integer aresRecordMessageSwitch=0;

    /**
     * 委外限制开关
     */
    @SwitchElement (name = "ares_out_source_switch")
    public Integer aresOutSourceSwitch = 0;

    @SwitchElement (name = "ares_user_job_switch")
    public Integer aresUserJobSwitch = 0;

    // 电催新算法业务开关
    @SwitchElement (name = "ares_tel_new_algorithm_switch")
    public Integer aresTelNewAlgorithmSwitch = 0;

    @SwitchElement (name = "ares_callassist_bound")
    public Integer aresCcallassistBound = 0;

    @SwitchElement (name = "ares_anti_fraud_switch")
    public Integer aresAntiFraudSwitch = 0;


    /**
     * 添加手机号
     */
    @SwitchElement (name = "ares_add_mobile_switch")
    public Integer aresAddMobileSwitch = 0;

    /**
     * 预测外呼
     */
    @SwitchElement (name = "ares_predict_call_switch")
    public Integer aresPredictCallSwitch = 0;

    /**
     * 发短信
     */
    @SwitchElement (name = "ares_sms_send_switch")
    public Integer aresSmsSendSwitch = 0;

    @SwitchElement (name = "ares_call_red_switch")
    public Integer aresCallRedSwitch = 0;


    /**
     * 减免数据权限开关
     */
    @SwitchElement (name = "ares_reduction_data_auth_switch")
    public Integer aresReductionDataAuthSwitch = 0;
    @SwitchElement (name = "ares_sensitive_switch")
    public Integer aresSensitiveSwitch = 0;

    @SwitchElement (name = "ares_record_message_duyan_switch")
    private Integer aresRecordMessageDuyanSwitch=0;
    /**
     * 人案开关
     */
    @SwitchElement (name = "ares_recommend_case_switch")
    private Integer aresRecommendCaseSwitch = 0;


    @SwitchElement (name = "ares_multi_concurrency_num_switch")
    private Integer aresMultiConcurrencyNumSwitch = 0;

    /**
     * 0 wss
     * 1 灰度sse
     * 2 sse
     */
    @SwitchElement (name = "ares_notice_push_switch")
    private Integer aresNoticePushSwitch = 0;


    /**
     * 0 多线程
     * 1 单线程
     */
    @SwitchElement (name = "ares_update_today_money_switch")
    private Integer updateTodayMoneySwitch = 0;

    /**
     * 监听工单开关
     */
    @SwitchElement(name = "ares_work_order_fistener_switch")
    private Integer aresWorkOrderFistenerSwitch = 0;
    /**
     * 显示号码策略开关
     */
    @SwitchElement(name = "show_number_strategy_switch")
    private Integer showNumberStrategySwitch = 0;

    /**
     * 获取个人联系方式开关
     */
    @SwitchElement(name = "get_personal_contact_switch")
    private Integer getPersonalContactSwitch = 0;


    /**
     * 规则码分案开关
     */
    @SwitchElement(name = "ares_rule_code_distribute_switch")
    private Integer ruleCodeDistributeSwitch = 0;

    /**
     * ares调用aresplus接口使用userModel的新老开关
     */
    @SwitchElement(name = "ares_user_model_switch")
    private Integer aresUserModelSwitch=0;

    /**
     * ares接口下线开关：0-关，1-开
     */
    @SwitchElement(name = "ares_api_close_switch")
    private Integer aresApiCloseSwitch = 1;

    /**
     * ares yixun 0 关闭 1 打开
     */
    @SwitchElement(name = "ares_genesys_switch")
    private Integer aresGenesysSwitch = 0;


    /**
     * ares yixun 0 亿迅 1 hecc
     */
    @SwitchElement(name = "ares_ai_asssict_switch")
    private Integer aresAiAssistSwitch = 0;

    /**
     * 0 手工小结 1 灰度 2 AI小结
     */
    @SwitchElement(name = "ares_ai_summary_switch")
    private Integer aiSummarySwitch = 0;

    /**
     * 0 开放 1 不开放
     */
    @SwitchElement(name = "ares_add_followup_switch")
    private Integer addFollowupSwitch = 0;

    /**
     * workPhoneCallRecordSwitch
     * 0 ares 1 aresplus
     */
    @SwitchElement(name = "work_phone_call_record_switch")
    private Integer workPhoneCallRecordSwitch = 0;

    /**
     * Es查询总开关
     * 0-关，1-开
     */
    @SwitchElement(name = "aresplus_es_switch")
    private Integer esSwitch = 1;
}
