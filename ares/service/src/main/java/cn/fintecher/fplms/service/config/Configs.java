package cn.fintecher.fplms.service.config;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.service.dto.DictDTO;
import cn.fintecher.fplms.service.dto.GuanYuanConfigDTO;
import cn.fintecher.fplms.service.dto.RecommendOfflineDeadTimeDTO;
import cn.fintecher.fplms.service.dto.WorkOrderReminderDTO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;


/**
 * The type Configs.
 */
@AppConf
@Getter
public class Configs {

    /**
     * 客服转接催收路由号
     */
    @ConfElement(name = "customersystem_cc_route_no_ares")
    private String ccRouteNo;

    /**
     * 催收转客服路由号
     */
    @ConfElement(name = "collection_to_cs_route_no")
    private String collectionToCsRouteNo;

    /**
     * 补全电话流水jobv2版本的开关
     */
    @ConfElement(name = "ares_call_record_connId_job_v2_switch")
    private Integer executeV2Switch = 0;

    /**
     * 新增电话流水方法根据呼叫类型来做的开关
     */
    @ConfElement(name = "ares_call_type_switch")
    private List<String> callTypeSwitch;

    /**
     * 新增手机账号配置手机供应商信息
     */
    @ConfElement(name = "ares_mobile_account_config")
    private MobileAccountConfig mobileAccountConfig;

    /**
     * 工作手机单次导入最大行数
     */
    @ConfElement(name = "work_phone_max_num")
    private Integer workPhoneMaxNum;

    @ConfElement(name = "ares_operator_prefix")
    private List<String> operatorPrefix;

    /**
     * 禁止复制粘贴功能开关
     */
    @ConfElement(name = "ares_isOpen_paste")
    private Integer isOpenPaste;
    @ConfElement(name = "ares_predict_query_url")
    private String aresPredictQueryUrl;

    @ConfElement(name = "ares_predict_rule_code")
    private List<String> aresPredictRuleCode;

    /**
     * 员工管理，离职枚举
     */
    @ConfElement(name = "ares_innersso_resign_code")
    private List<String> resignCode;

    /**
     * 水平越权开关
     */
    @ConfElement(name = "ares_horizontal_auth_switch")
    private Integer horizontalAuthSwitch;


    /**
     * 扣款渠道
     */
    @ConfElement(name = "ares_repayChannel")
    private Map<String, String> repayChannel;

    /**
     * 资金基本信息配置
     */
    @ConfElement(name = ConfigContextConts.FUNDS_PARTNER_CONFIG)
    private Map<String, FundsPartner> fundsPartnerConfig;

    /**
     * 需要过滤的规则码信息
     */
    @ConfElement(name = "ares_exclude_rule_code")
    private List<String> needExcludeRuleCodes;

    /**
     * 垂直越权开关一
     */
    @ConfElement(name = "ares_is_vertical_auth_button")
    private Integer isVerticalAuthSwitch = 0;

    /**
     * 委外客户列表全量流案，全量回收操作线程池配置大小
     */
    @ConfElement(name = "out_source_customer_thread_count")
    private Integer outSourceCustomerThreadCount =15;



    /**
     * 历史催记recordSid加密密码
     */
    @ConfElement(name = "ares_record_sid_password")
    private String recordSidPassword;

    @ConfElement(name = "ares_out_source_hand_count_cust_field") // 手别管理字段
    private LinkedHashMap<String, String> aresOutsourceHandCountCustField;

    @ConfElement(name = "ares_out_source_hand_count_order_field") // 手别管理字段
    private LinkedHashMap<String, String> aresOutsourceHandCountOrderField;

    /**
     * The Outsource folder name.
     */
    @ConfElement(name = "collection_out_source_folderName")
    public String outsourceFolderName;

//    @ConfElement(name = "out_source_bucket_name")
//    public String outsourceBucketName;

    /**
     * The Weiwai encode accounts.
     */
    @ConfElement(name = "weiwai_encode_accounts")
    public List<String> weiwaiEncodeAccounts;


    /**
     * The Weiwai encode opening.
     */
    @ConfElement(name = "weiwai_encode_opening")
    public boolean weiwaiEncodeOpening;

    /**
     * The Weiwai encode rules.
     */
    @ConfElement(name = "weiwai_encode_rules")
    public String weiwaiEncodeRules;

    @ConfElement(name = "ares_outsource_order_tag_mapping") // 订单标签映射
    private HashMap<String, String> aresOutsourceOrderTagMapping;

    /**
     * 亿讯录音文件地址
     */
    @ConfElement(name = "yixun_luyindiz_ivrhandletype")
    private String ivrHandleType;

    /**
     * 录音地址请求数量
     */
    @ConfElement(name = "ares_call_record_file_number")
    private Integer callRecordFileNumber = 400;

    /**
     * 查询JOB：
     * 1：历史JOB查30天以外的
     * 2：当前JOB查30天以内的
     */
    @ConfElement(name = "history_call_record_day")
    private Integer historyCallRecordDay = 30;

    /**
     * 话务补偿数量-call_id
     */
    @ConfElement(name = "ares_call_record_compensate_number")
    private Integer callRecordCompensateNumber = 400;

    /**
     * 话务补偿数量-conn_id
     */
    @ConfElement(name = "ares_call_record_info_number")
    private Integer callRecordInfoNumber = 400;
    /**
     * 法诉名单configCode
     */
    @ConfElement(name = "legal_listing_config_code")
    private String legalListingConfigCode;

    /**
     * 超放名单configCode
     */
    @ConfElement(name = "over_loan_listing_config_code")
    private String overLoanListingConfigCode;

    /**
     * AI供应商配置
     */
    @ConfElement(name = "collection_c2o_param_conf")
    private Map<String,String> aiSourceCodeMap;

    /**
     * AI转人工灰度配置
     */
    @ConfElement(name = "ares_case_ai_import_transfer_test_filter")
    private Integer aresCaseAiImportTransferTestFilter;

    /**
     * AI转人工灰度配置
     */
    @ConfElement(name = "ares_case_ai_import_transfer_time")
    private Map<String,String> aresCaseAiImportTransferTime;

    /**
     * 临时话务补偿URL
     * 生产 10.50.154.22
     */
    @ConfElement(name = "ares_temp_call_record_compensate_url")
    private String tempCallRecordCompensateUrl = "http://172.19.10.212:8686/api/ocs/verify";

    /**
     * 临时话务补偿数量-call_id and conn_id
     */
    @ConfElement(name = "ares_temp_call_record_compensate_number")
    private Integer tempCallRecordCompensateNumber = 400;

    /**
     * 话务JOB Redis 过期时间设置 - 单位：天
     */
    @ConfElement(name = "ares_call_record_compensate_redis_expire")
    private Integer callRecordCompensateRedisExpire = 1;

    /**
     * 历史录音JOB Redis 过期时间设置 - 单位：天
     */
    @ConfElement(name = "history_ares_call_record_compensate_redis_expire")
    private Integer historyCallRecordCompensateRedisExpire = 3;

    @ConfElement(name = "ares_work_order_resource_mapping") // 工单资源映射
    private HashMap<String, Long> aresWorkOrderResourceMapping;

    @ConfElement(name = "ares_work_order_expire_day") // 工单过期时间
    private Integer aresWorkOrderExpireDay = 5;

    /**
     * The Ares bpm account.
     */
    @ConfElement(name = "ares_bpm_account") //查看bpm工单附件账号
    public String aresBpmAccount;

    /**
     * The Ares work order qa role id.
     */
    @ConfElement(name = "ares_work_order_qa_role_id_v2") //工单质检员角色id
    public List<Long> aresWorkOrderQARoleId = new ArrayList<>();

    /**
     * The Ares work order transfer.
     */
    @ConfElement(name = "ares_work_order_transfer") //客服工单转派
    public Map<String, Long> aresWorkOrderTransfer;

    /**
     * 号码平台映射表
     */
    @ConfElement(name = "ares_phone_relation_mapping")
    private HashMap<String, String> aresPhoneRelationMapping;

    /**
     * 号码平台灰度角色
     */
    @ConfElement(name = "ares_phone_platform_role")
    private Long aresPhonePlatformRole;

    /**
     * ares号码社会关系映射
     */
    @ConfElement(name = "ares_phone_social_relation_mapping")
    private HashMap<String, String> aresPhoneSocialRelationMapping;

    /**
     * 质检联系人关系配置
     */
    @ConfElement(name = "ares_contact_relation")
    private List<String> aresContactRelation;

    /**
     * 质检联系人时间设置 - 单位：天
     */
    @ConfElement(name = "ares_call_record_interval")
    private Integer callRecordInterval = 3;


    /**
     * ares号码社会关系映射
     */
    @ConfElement(name = "ares_case_result_import_job_split_num")
    private Integer aresCaseResultImportJobSplitNum;

    /**
     * 兜底规则配置
     */
    @ConfElement(name = "ares_case_distribute_dou_di_rules")
    private List<String> caseDistributeDouDiRules = new ArrayList();

    /**
     * 兜底规则批次大小配置
     */
    @ConfElement(name = "ares_case_distribute_dou_di_rule_batch_size")
    private Integer caseDistributeDouDiRuleBatchSize = 2000;

    /**
     * 工作手机来电呼入号码规则
     */
    @ConfElement(name = "work_phone_call_in_phone_rule")
    private String workPhoneCallInPhoneRule = "^1\\d{10}$";

    /**
     * The Over loan list.
     */
    @ConfElement(name = "ares_over_loan_list")
    public Map<String, List<String>> overLoanList;

    /**
     * ares号码类型转换配置表
     */
    @ConfElement(name = "ares_phone_type_convert_map")
    public Map<String, String> phoneTypeConvertMap;


    /**
     * The Ares ignore tag value.
     */
    @ConfElement(name = "ares_ignore_tag_value")
    public List<String> aresIgnoreTagValue = new ArrayList<>();


    /**
     * The Ares outsource hand level.
     */
    @ConfElement(name = "ares_outsource_hand_level") //委外手别常量名
    public String aresOutsourceHandLevel;

    /**
     * The Outsource customer temp size.
     */
    @ConfElement(name = "outsource_customer_temp_size") //委外临时客户插入数量
    public int outsourceCustomerTempSize = 1000;

    /**
     * The Ares outsource config.
     */
    @ConfElement(name = "ares_outsource_config") //委外分配确认开关
    public String aresOutsourceConfig;
    /**
     * AI催记接听状态Map映射
     */
    @ConfElement(name = "ares_ai_call_record_answer_status")
    private LinkedHashMap<String, String> aiCallRecordAnswerStatus;
    /**
     * AI催记沟通结果Map映射
     */
    @ConfElement(name = "ares_ai_call_record_communication_result")
    private LinkedHashMap<String, String> aiCallRecordCommunicationResult;

    /**
     * The Ares person contact special symbols.
     */
    @ConfElement(name = "ares_person_contact_special_symbols")
    public List<String> aresPersonContactSpecialSymbols = new ArrayList<>();

    /**
     * 实时转人工场景灰度
     */
    @ConfElement(name = "ares_grayscale_of_scene_to_manu")
    public List<String> grayscaleScenes = new ArrayList<>();
    /**
     * The Ares sms template type.
     */
    @ConfElement(name = "ares_sms_template_type")
    public List<String> aresSmsTemplateType= new ArrayList<>();

    /**
     * 直辖市
     */
    @ConfElement(name = "ares_municipality")
    public List<String> aresMunicipality= new ArrayList<>();

    /**
     * The Ares pre status funds.
     */
    @ConfElement(name = "ares_pre_status_funds")
    public Map<String,FundBackConfig> aresPreStatusFunds= new HashMap<>();

    /**
     * The Ares outsource exception.
     */
    @ConfElement(name = "ares_outsource_exception") //委外是否抛出异常
    public String aresOutsourceException = "close";
    /**
     * 银行卡渠道枚举配置
     */
    @ConfElement(name = "ares_card_function_config")
    private Map<String, String> aresCardFunctionConfig;


    /**
     * 客户标签调整申请批量插入大小
     */
    @ConfElement(name = "ares_case_tag_adjust_apply_batch_insert_size")
    public int caseTagAdjustApplyBatchInsertSize = 1000;

    @ConfElement(name = "ares_feature_type_param")
    private String getFeatureTypeParam;

    /**
     * The Init visible.
     */
    @ConfElement(name = "call_assist_init_visible")
    public String initVisible="open";

    /**
     * The Stop visible.
     */
    @ConfElement(name = "call_assist_stop_visible")
    public String stopVisible="open";

    /**
     * The Cache login.
     */
    @ConfElement(name = "call_assist_cache_login")
    public String cacheLogin="close";

    /**
     * 资信产品授权Token
     */
    @ConfElement(name = "ares_credit_token")
    private String creditToken = "";

    /**
     * 资信号码标签
     */
    @ConfElement(name = "ares_credit_mobile_status")
    private Map<String, String> creditMobileStatus = new HashMap<>();

    /**
     * ai转人工案件逾期天数限制配置
     */
    @ConfElement(name = "ares_aiTransfer_overDueDays")
    private List<String> aresAiTransferOverDueDays;

    /**
     * The Credit cache day.
     */
    @ConfElement(name = "ares_credit_cacheDay")
    public Integer creditCacheDay = 1;


    @ConfElement(name = "ares_fellow_record_repair_time")
    private Integer aresFellowRecordRepairTime =0;

    /**
     * 人案离线job单个线程经办数量
     */
    @ConfElement(name = "ares_case_handle_match_thread_user_count")
    private Integer caseHandleMatchThreadUserCount = 1;


    @ConfElement(name = "ares_repay_limit_num")
    private Integer repayResultLimitNum=20000;

    /**
     * 查询JOB-话务：
     */
    @ConfElement(name = "calluuid_record_day")
    private Integer callUuidRecordDay = 30;

    /**
     * The Followup call type.
     */
    @ConfElement(name = "ares_followup_call_type")
    public Map<String, String> followupCallType = new HashMap<>();

    /**
     *贷后催收特殊资方订单过滤配置
     */
    @ConfElement(name = "collection_special_fund_order_filter")
    private Map<String, String> collectionSpecialFundOrderFilter = Maps.newHashMap();
    /**
     * 减免记录-状态
     */
    @ConfElement(name = "ares_reduction_record_status")
    private List<DictDTO> reductionRecordStatus;
    /**
     * 减免记录-调整分类
     */
    @ConfElement(name = "ares_reduction_adjustment_category")
    private List<DictDTO> reductionAdjustmentCategory;
    /**
     * 减免记录-调整范围
     */
    @ConfElement(name = "ares_reduction_adjustment_range")
    private List<DictDTO> reductionAdjustmentRange;

    /**
     * 智能推荐时间窗口配置
     */
    @ConfElement(name = "ares_recommend_duration_config")
    public Map<String, String> aresRecommendDurationConfig = new HashMap<>();

    /**
     * 反欺诈名单code
     */
    @ConfElement(name = "ares_fqz_code_config")
    public List<FQZCodeConfig> aresFQZCodeConfig = new ArrayList<>();


    /**
     * 小程序类型提醒
     */
    @ConfElement(name = "ares_mini_program_login_type")
    public List<LoginTypeConfig> aresMiniProgramLoginType = new ArrayList<>();
    /**
     * 扣款查询列表-扣款方式
     */
    @ConfElement(name = "ares_deduct_way")
    private List<DictDTO> deductWay;
    /**
     * 扣款查询列表-扣款状态
     */
    @ConfElement(name = "ares_deduct_status")
    private List<DictDTO> deductStatus;
    /**
     * 人工扣款发起-扣款类型
     */
    @ConfElement(name = "ares_deduct_type")
    private List<DictDTO> deductType;

    /**
     * 用户上传材料发送短信次数上线
     */
    @ConfElement(name = "ares_user_supplement_send_count")
    public long aresUserSupplementSendCount = 1;
    /**
     * 策略扣款事件Code
     */
    @ConfElement(name = "ares_event_deduct_strategy_code")
    private String eventDeductStrategyCode = "ares_apy_sty_det";

    @ConfElement(name = "aresplus_stop_urging_role_codes") // 停催规则码
    private List<String> aresRuleCodes;
    /**
     * 录音上传完成事件Code
     */
    @ConfElement(name = "collectioncore_recordingfinishresult_eventCode")
    private String recordingFinishResultEventCode = "system_atom_push_recording_event";



    @ConfElement(name = "ares_session_time_length_role_list")
    private List<Long> sessionTimeLengthRoleList = new ArrayList<>();

    @ConfElement(name = "ares_role_session_time_length")
    private Integer roleSessionTimeLength = 180;



    @ConfElement(name = "ares_credit_contact_flag")
    private String aresCreditContact = "open";

    /**
     * 催记保存事件Code
     */
    @ConfElement(name = "ares_save_followup_event")
    private String saveFollowupRecordEventCode = "usr_comp_folwup";

    @ConfElement(name = "send_ares_save_followup_event")
    private String sendSaveFollowupRecordEvent = "open";

    @ConfElement(name = "ares_fellow_record_time")
    private Integer aresFellowRecordTime = -3;
    @ConfElement(name = "ares_fellow_record_last_time")
    private Integer aresFellowRecordLastTime = -1;
    @ConfElement(name = "ares_call_record_sub_time")
    private Integer aresCallRecordSubTime = -3;

    @ConfElement(name = "ares_feature_scene_flag")
    private String aresFeatureScene = "open";

    @ConfElement(name = "ares_list_hub_flag")
    private String aresListHubTag = "open";


    @ConfElement(name = "ares_call_record_history_day")
    private Integer aresCallRecordHistoryDay = -60;

    /**
     * 人案离线兜底时间
     */
    @ConfElement(name = "ares_recommend_offline_deadTime")
    public String aresRecommendOfflineDeadTime = "7";

    /**
     * 人案离线兜底时间
     */
    @ConfElement(name = "ares_recommend_offline_deadTime_v2")
    public RecommendOfflineDeadTimeDTO aresRecommendOfflineDeadTimeV2 = new RecommendOfflineDeadTimeDTO(7, 30);
    /**
     * 观远
     */
    @ConfElement(name = "ares_guan_yuan_config")
    private GuanYuanConfigDTO guanYuanConfigDTO;
    /**
     * Ares灰度配置-电催
     */
    @ConfElement(name = "ares_tel_gray_config")
    private String telGrayConfig = CommonFlag.NO.name();
    /**
     * Ares灰度配置-委外
     */
    @ConfElement(name = "ares_out_gray_config")
    private String outGrayConfig = CommonFlag.NO.name();
    /**
     * Ares灰度配置-inbound查询
     */
    @ConfElement(name = "ares_inbound_search_config")
    private String inboundSearchConfig = CommonFlag.NO.name();

    @ConfElement(name = "ares_list_hub_tag_contact")
    private String aresListHubTagContact="G202301091";

    @ConfElement(name = "ares_predict_call_info_agent")
    private String aresPredictCallInfoAgent="30018";

    @ConfElement(name = "ares_predict_call_info_config")
    private String aresPredictCallInfoConfig="open";

    /**
     * 数据权限支持的菜单
     */
    @ConfElement(name = "ares_data_auth_support")
    public String dataAuthSupport;

    /**
     * 质检客服工单 流程质检项+语义点
     */
    @ConfElement(name = "ares_qa_work_order_process_and_label")
    private List<String> aresQAWorkOrderProcessAndLabel = new ArrayList<>();

    /**
     * 质检工单提示频率
     */
    @ConfElement(name = "ares_work_order_reminder")
    private Map<String, WorkOrderReminderDTO> aresWorkOrderReminder = new HashMap<>();

    /**
     * 工单会话类型
     */
    @ConfElement(name = "aresplus_work_order_session_type")
    private Map<String, String> qualitySessionType = new HashMap<>();

    /**
     * The Sensitive url.
     */
    @ConfElement(name = "ares_sensitive_url")
    public List<String> sensitiveUrl= new ArrayList<>();

    /**
     * 工作手机关机重启执行bizkey
     */
    @ConfElement(name = "work_phone_shutdown_restart_key")
    public String workPphoneShutdownRestartKey;

    /**
     * 工作手机关机、重启功能是否启用
     */
    @ConfElement(name = "work_phone_shutdown_restart_used_key")
    public String workPphoneShutdownRestartUsedKey="false";

    /**
     * 新老算法开关
     */
    @ConfElement(name = "ares_allocation_config")
    public String aresAllocationConfig = "1";

    /**
     * The Duyan bucket name.
     */
    @ConfElement(name = "duyan_bucket_name")
    public String duyanBucketName;

    /**
     * 度言初始化事件里的参数
     */
    @ConfElement(name = "ares_duyan_configs")
    public Map<String, String> aresDuyanConfigs = Maps.newHashMap();

    /**
     * 度言apiKey
     */
    @ConfElement(name = "ares_duyan_apiKey")
    public String aresDuyanApiKey = "P83jSmrqL6PnYb81BsydBagw7Di1BKh1";

    /**
     * urlfilter中url配置
     */
    @ConfElement(name = "ares_urlfilter_url")
    public List<String> urlFileterUrl= new ArrayList<>();

    /**
     * webconfig2中url配置
     */
    @ConfElement(name = "ares_webconfig2_url")
    public List<String> webConfig2Url= new ArrayList<>();
    /**
     * 案件黑名单过滤url
     */
    @ConfElement(name = "ares_black_case_filter_url")
    public List<String> blackCaseFilterUrl = new ArrayList<>();
    /**
     * 在北森同步创建新的账号时 默认的机构code
     */
    @ConfElement(name = "ares_innersso_user_default_dept_code")
    private String innerssoUserDefaultDeptCode = "00000000";
    /**
     * sftp 文件上传重试次数
     */
    @ConfElement(name = "ares_sftp_upload_retry_num")
    public Integer sftpUploadReTryNum=3;

    @ConfElement(name = "ares_ai_route_no")
    private String aiRouteNo;

    @ConfElement(name = "ares_job_batch_count")
    private Integer aresJobBatchCount = 1000;
    @ConfElement(name = "ares_case_info_record_batch_size")
    private Integer caseInfoRecordBatchSize = 500;


    /**
     * 电话码
     */
    @ConfElement(name = "ares_phone_code")
    public Map<String, String> aresPhoneCode = Maps.newHashMap();


    /**
     * 电话码最大行数
     */
    @ConfElement(name = "phone_code_max_num")
    private Integer phoneCodeMaxNum=200;


    /**
     * 电话码最大天数
     */
    @ConfElement(name = "phone_code_max_day")
    private Integer phoneCodeMaxDay=5;

    @ConfElement(name = "ares_session_logout_time")
    private Long aresSessionLogoutTime = 10l;
    /**
     * 批量提交SQL条数
     */
    @ConfElement(name = "ares_sql_batch_size")
    private Integer aresSqlBatchSize = 500;

    @ConfElement(name = "ares_ai_to_manual_check_rule_category")
    private Integer aresAiToManualCheckRuleCategory = 1;
    /**
     * 虚拟经办
     */
    @ConfElement(name = "ares_virtual_user")
    private Set<Long> virtualAgency = new HashSet<>();


    @ConfElement(name = "ares_multi_concurrency_num_key")
    private String aresMultiConcurrencyNumKey = "PF-collectionSys-2024-02-281709111200417";

    @ConfElement(name = "ares_notice_push_gay_list")
    private List<Long> noticePushGayList= new ArrayList<>();


    @ConfElement(name = "ares_notice_push_limit_num")
    private Integer noticePushLimitNum= 5;

    /**
     * 工作手机封卡执行bizkey
     */
    @ConfElement(name = "work_phone_suspend_key")
    public String workPhoneSuspendKey;

    /**
     * 工单任务摘要
     */
    @ConfElement(name = "aresplus_work_order_task_type")
    public List<DictDTO> workOrderTaskType;

    /**
     * tiaojieKey
     */
    @ConfElement(name = "ares_tiaojie_key")
    public String tiaojieKey="off_act_cq_tiaojie_new_whtjjg";


    /**
     * yixun_stop_url
     */
    @ConfElement(name = "ares_yixun_stop_url")
    public String yixunStopUrl="/api/v2/service/ssg/callback/stop/";


    /**
     * multiCallLimitNum
     */
    @ConfElement(name = "ares_multi_call_limit_num")
    public Integer multiCallLimitNum=200;
    /**
     * 减免bizKey
     */
    @ConfElement(name = "collection_reduction_config")
    private Map<String, String> reductionConf;

    /**
     * showNumberStrategyGrayscale
     * 特殊逻辑如果其中就一个数据，并且为0，说明灰度解除，所有人员都在新逻辑
     */
    @ConfElement(name = "show_number_strategy_grayscale")
    public List<Long> showNumberStrategyGrayscale;

    /**
     * ares_show_number_strategy_key
     */
    @ConfElement(name = "ares_show_number_strategy_key")
    public String aresShowNumberStrategyKey = "PF-collectionSys-2024-11-141731552857205";

    /**
     * ares_number_strategy_thread_count
     */
    @ConfElement(name = "ares_number_strategy_thread_count")
    public Integer aresNumberStrategyThreadCount = 2;

    /**
     * ares_number_strategy_timeout
     */
    @ConfElement(name = "ares_number_strategy_timeout")
    public Integer aresNumberStrategyTimeout = 1;

    /**
     * cloudMobileSmsQueryDay
     */
    @ConfElement(name = "ares_cloud_mobile_sms_query_day")
    public Integer cloudMobileSmsQueryDay=-60;

    /**
     * 辅助规则分配方式
     */
    @ConfElement(name = "ares_assist_rule_code_distribution_mode")
    public Map<String, String> assistRuleCodeDistributionMode;

    @ConfElement(name = "ares_work_order_expire_day_v2") // 工单过期时间
    private Map<String, Integer> newAresWorkOrderExpireDay;

    /**
     * aresWorkOrderApprovalType
     */
    @ConfElement(name = "ares_work_order_approval_type")
    private List<String> aresWorkOrderApprovalType;
    /**
     * hecc bucket name
     */
    @ConfElement(name = "ares_hecc_bucket_name")
    public String heccBucketName="lattebank-callcenteraudio-sit";


    /**
     * hecc bucket name
     */
    @ConfElement(name = "ares_genesys_type")
    public String aresGenesysType="close";


    /**
     * hecc 一键多呼callback地址
     */
    @ConfElement(name = "ares_hecc_ssg_callbackUrl")
    private String heccSsgCallbackUrl;

    /**
     * 默认呼叫号码
     */
    @ConfElement(name = "ares_default_calling_number")
    private String defaultCallingNumber="22";

    /**
     * hecc ai queueCode
     */
    @ConfElement(name = "ares_hecc_ai_queue_code")
    private String heccAiQueueCode="jtAICC";

    /**
     * The Query last agent day.
     */
    @ConfElement(name = "ares_query_last_agent_day")
    public Integer queryLastAgentDay = 1;

    /**
     * ai小结角色id
     */
    @ConfElement(name = "ares_ai_summary_role_id")
    private String aiSummaryRoleId="7695";

    /**
     * workMobileSmsQueryDay
     */
    @ConfElement(name = "ares_work_mobile_sms_query_day")
    public Integer workMobileSmsQueryDay=-60;
    /**
     * 徽章佩戴最大次数
     */
    @ConfElement(name = "ares_badge_wear_max_count")
    public Map<String, Integer> aresBadgeWearMaxCount = new HashMap<String, Integer>() {{
        put("251560012259", 5);
        put("251560012260", 10);
    }};

    /**
     * 徽章展示最大次数
     */
    @ConfElement(name = "ares_badge_show_max_count")
    public Integer aresBadgeShowMaxCount = 4;

    /**
     * 徽章租户
     */
    @ConfElement(name = "ares_badge_tenant_code")
    public String aresBadgeTenantCode = "postLoan";

    /**
     * ares_badge_team_user_count_max
     */
    @ConfElement(name = "ares_badge_team_user_count_max")
    public Integer badgeTeamUserCountMax = 500;


    /**
     * tenant system param.
     */
    @ConfElement(name = "ares_tenant_system_param")
    public Map<String, Map<String, String>> tenantSystemParam = new HashMap<>();

    /**
     * 剧本推荐判断是否有最新数据的约定分钟数
     */
    @ConfElement(name = "ares_ai_script_data_mins")
    private Integer aiScriptDataMins = 30;

    /**
     * 联系人关系-本人(注册号码)
     */
    @ConfElement(name = "ares_contact_relation_is_self")
    public List<String> contactRelationIsSelf = Lists.newArrayList("本人(注册号码)", "银行卡预留手机号");

    /**
     * 贷后接通率统计窗口大小（分钟）— REQ-34649
     * <p>取值范围：1-60 之间且能整除 60 的正整数。读 RT key 时按此窗口计算 slot。
     * <p>仅作用于贷后侧（DH）：需与 collection 采集端的 dh_rate_window_minutes 保持一致。
     */
    @ConfElement(name = "dh_rate_window_minutes")
    private Integer dhRateWindowMinutes = 60;

}


