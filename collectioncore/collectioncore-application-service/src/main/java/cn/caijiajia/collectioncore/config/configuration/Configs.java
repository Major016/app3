package cn.caijiajia.collectioncore.config.configuration;

import cn.caijiajia.aibotengine.common.bo.AiRobotAgentConfigBO;
import cn.caijiajia.aibotengine.common.bo.AiRobotRoleConfig;
import cn.caijiajia.collectioncore.common.resp.TemplateConfigResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotConfigsOptionsResp;
import cn.caijiajia.collectioncore.common.vo.QualityProcessKeyVo;
import cn.caijiajia.collectioncore.common.vo.QualityUnionPageVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.CommonQuestionVo;
import cn.caijiajia.collectioncore.domain.bo.*;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 配置中心
 *
 * @author xiongzixuan
 * @date 2021/7/17 2:52 下午
 */
@Getter
@AppConf
public class Configs {

    /**
     * 渠道供应商接口映射
     */
    @ConfElement(name = "collectioncore_channel_api_mapping")
    private Map<String, Map<String, String>> channelApiMapping;

    /**
     * 外呼开始时间
     */
    @ConfElement(name = "collectioncore_callBeginTime")
    private String callBeginTime;

    /**
     * 外呼结束时间
     */
    @ConfElement(name = "collectioncore_callEndTime")
    private String callEndTime;

    /**
     * 外呼黑名单key
     */
    @ConfElement(name = "collectioncore_uid_configCode")
    private String uidConfigCode;

    /**
     * 外呼黑名单领域key
     */
    @ConfElement(name = "collectioncore_uid_domin")
    private String uidDomin;

    /**
     * 禁呼手机号key
     */
    @ConfElement(name = "collectioncore_mobile_configCode")
    private String mobileConfigCode;

    /**
     * 禁呼手机号领域key
     */
    @ConfElement(name = "collectioncore_mobile_domin")
    private String mobileDomin;

    /**
     * 流程keyV2
     */
    @ConfElement(name = "collectioncore_bizflow_key_v2")
    private String bizflowKeyV2;

    /**
     * 流程version
     */
    @ConfElement(name = "collectioncore_bizflow_version")
    private String bizflowVersion;

    /**
     * 外呼超时时间
     */
    @ConfElement(name = "collectioncore_time_out_key")
    private Integer timeOut;

    /**
     * 后端管理页面-外呼记录查询-外呼状态下拉框
     */
    @ConfElement(name = "collectioncore_html_call_status_key")
    private Map<String, String> callStatus;

    /**
     * 后端管理页面-外呼记录查询-接通结果下拉框
     */
    @ConfElement(name = "collectioncore_html_answer_status_key")
    private Map<String, String> answerStatus;

    /**
     * 贷后-外呼记录分页查询条件-沟通结果下拉框
     */
    @ConfElement(name = "collectioncore_html_communication_result_key")
    private Map<String, String> communicationResult;
    /**
     * 电销-外呼记录分页查询条件-沟通结果下拉框
     */
    @ConfElement(name = "dx_communication_result_key")
    private Map<String, String> dxCommunicationResult;

    /**
     * 后端管理页面-外呼记录查询-请求状态下拉框
     */
    @ConfElement(name = "collectioncore_html_status_detail_key")
    private Map<String, String> statusDetail;

    /**
     * 94外网访问网关配置
     */
    @ConfElement(name = "egress_collectioncore_record_download")
    private Map<String, String> egressHost;

    @ConfElement(name = "collection_call_back_beanName_mapping")
    private Map<String, String> callBackBeanNameMapping;

    /**
     * 消息延迟时间
     */
    @ConfElement(name = "message_delay_time")
    private Integer messageDelayTime;

    /**
     * 预测外呼推送名单时间间隔
     */
    @ConfElement(name = "predict_push_sellpTime")
    private Long sellpTime = 1000l * 60 * 5;

    /**
     * 预测外呼推送案件配置
     */
    @ConfElement(name = "collectioncore_predict_call_push_case_config")
    private PredictCallPushCaseConfigBo predictCallPushCaseConfigBo = new PredictCallPushCaseConfigBo();

    /**
     * 预测外呼推送案件配置
     */
    @ConfElement(name = "collectioncore_predict_call_condition")
    private Map<String, List> predictCallCondition = new HashMap<>();

    /**
     * 关联系统页面配置
     */
    @ConfElement(name = "collectioncore_quality_union_page_config")
    private Map<String, QualityUnionPageVo> qualityUnionPageConfig;

    /**
     * BPM流程KEY配置
     */
    @ConfElement(name = "collectioncore_quality_bpm_process_key_config")
    private Map<String, QualityProcessKeyVo> qualityBpmProcessKeyConfig;

    /**
     * 质检单流水号KEY配置
     */
    @ConfElement(name = "collectioncore_quality_order_no_key_config")
    private String qualityOrderNoKey;

    /**
     * BPM流程节点条件变量映射
     */
    @ConfElement(name = "collectioncore_quality_bpm_param_mapping_config")
    private Map<String, Map<String,String>> qualityBpmParamMapping;

    @ConfElement(name = "collectioncore_quality_order_detail_url_prefix")
    private String qualityOrderDetailUrlPrefix;

    /**
     * 质检单发起人默认账号uid配置
     */
    @ConfElement(name = "collectioncore_quality_bpm_start_uid_config")
    private Map<String, String> qualityBpmStartUidConfig;

    /**
     * 循环接口每次请求数量
     */
    @ConfElement(name = "collectioncore_quality_request_size_config")
    private Integer size;

    /**
     * 循环补偿默认分页大小
     */
    @ConfElement(name = "collectioncore_compensation_pageSize_config")
    private Integer pageSize;

    /**
     * 循环上传录音接口重试次数
     */
    @ConfElement(name = "collectioncore_quality_xunhuan_uploadrd_repeat_num")
    private Integer uploadRecordRepeatNum;

    /**
     * 循环上传组织架构接口重试次数
     */
    @ConfElement(name = "collectioncore_quality_xunhuan_org_repeat_num")
    private Integer orgRepeatNum;

    /**
     * 循环上传员工接口重试次数
     */
    @ConfElement(name = "collectioncore_quality_xunhuan_staff_repeat_num")
    private Integer staffRepeatNum;

    /**
     * 晚间归并重试次数
     */
    @ConfElement(name = "collectioncore_merge_repeat_num")
    private Integer mergeRepeatNum;

    /**
     * 晚间归并每次拉取奥创数据数量
     */
    @ConfElement(name = "collectioncore_merge_load_num")
    private Integer mergeLoadNum;

    /**
     * 上传人员deptCode配置
     */
    @ConfElement(name = "collectioncore_sync_staff_param")
    private Map<String, String> syncStaffMap;

    /**
     * genesys oss前缀
     */
    @ConfElement(name = "collectioncore_recording_genesys_oss_prefix")
    private String genesysOssPrefix;

    /**
     * workphone oss前缀
     */
    @ConfElement(name = "collectioncore_recording_workphone_oss_prefix")
    private String workphoneOssPrefix;

    /**
     * 度言 oss前缀
     */
    @ConfElement(name = "collectioncore_recording_duyan_oss_prefix")
    private String duyanOssPrefix;
    /**
     * 自研hecc oss前缀
     * 测试环境 lattebank-callcenteraudio-sit
     * 生产环境  lattebank-callcenteraudio-prod
     */
    @ConfElement(name = "collectioncore_recording_hecc_oss_prefix")
    private String heccOssPrefix = "oss://lattebank-callcenteraudio-sit/";

    /**
     * 补偿次数阈值
     */
    @ConfElement(name = "collectioncore_compensation_num_limit")
    private Integer comNumlimt;
    /**
     * 模板配置
     */
    @ConfElement(name = "collectioncore_business_plan_configs")
    private List<TemplateConfigResp.TemplateConfig> templateConfigs;


    /**
     * 循环质检结果MQ广播开关 SwitchEnum,ON or OFF
     */
    @ConfElement(name = "collectioncore_quality_result_mq_broadcast_switch")
    private String qualityResultMqBroadcastSwitch;

    /**
     * 微信归并租户id
     */
    @ConfElement(name = "collectioncore_merge_wechat_tenantid")
    private String tenantId;

    @ConfElement(name = "collectioncore_merge_record_msg_date")
    private String mergeMsgDate;
    /**
     * 奥创 历史录音同步的日期
     */
    @ConfElement(name = "collectioncore_aochuang_merge_record_date")
    private String aoChuangMsgDate;

    /**
     * ai外呼结果消息事件code
     */
    @ConfElement(name = "collectioncore_airesult_eventCode")
    private String aiEventCode;

    /**
     * ai外呼结果消息事件code
     */
    @ConfElement(name = "collectioncore_dx_airesult_eventCode")
    private String dxAiEventCode;


    /**
     * 循环人工复检质检结果事件消息code
     */
    @ConfElement(name = "collectioncore_qualityresult_eventCode")
    private String qualityResultEventCode;
    /**
     * 循环AI质检结果事件消息code
     */
    @ConfElement(name = "ai_quality_result_eventCode")
    private String aiQualityResultEventCode;

    /**
     * 会话归并完成code
     */
    @ConfElement(name = "collectioncore_wechatresult_eventCode")
    private String wechatResultEventCode;

    /**
     * 录音上传完成code
     */
    @ConfElement(name = "collectioncore_recordingfinishresult_eventCode")
    private String recordingFinishResultEventCode;


    /**
     * AI质检结果MQ广播开关 SwitchEnum,ON or OFF
     */
    @ConfElement(name = "collectioncore_quality_work_order_mq_switch")
    private String qualityWorkOrderMqSwitch;


    /**
     * 质检回话类型
     *
     * 迁移到作业系统，下一个版本此配置废弃
     */
    @ConfElement(name = "collectioncore_quality_session_type")
    private Map<String, String> qualitySessionType;

    /**
     * obtainSendResultJob 数据筛选截止时间限制
     */
    @ConfElement(name = "collectioncore_ai_call_job_endTime_limit")
    private Integer obtainSendResultJobEndTimeLimit = 10;

    /**
     * 业务线对应循环的AK
     */
    @ConfElement(name = "collectioncore_business_ak")
    private Map<String, String> businessAkMap;

    /**
     * 业务线对应循环的secret
     */
    @ConfElement(name = "collectioncore_business_secret")
    private Map<String, String> businessSecretMap;

    /**
     * 循环接口url
     */
    @ConfElement(name = "collectioncore_xunhuan_url")
    private Map<String, String> xunhuanUrlMap;

    /**
     * 业务线对应mq
     */
    @ConfElement(name = "collectioncore_business_mq")
    private Map<String, String> businessMqMap;

    /**
     * 工作手机关机或重启
     */
    @ConfElement(name = "collectioncore_shutdown_restart_type")
    private String shutdownOrRestartType;

    /**
     * job跑批时间限制
     */
    @ConfElement(name = "AIrecordMoveJobRunTime_limit")
    private Map<String, Integer> recordMoveJobRunTimeLimit;

    /**
     * 贷后外呼对象
     */
    @ConfElement(name = "collectioncore_html_outbound_object_key")
    private Map<String, String> outboundObject;
    /**
     * 电销外呼对象
     */
    @ConfElement(name = "dx_outbound_object_enum")
    private Map<String, String> dxOutboundObject;


    @ConfElement(name = "ai_call_task_push")
    private Map<String, AiCallTaskPushConfigBo> aiCallTaskPushMapping;

    /**
     * 内部员工变量
     */
    @ConfElement(name = "ai_internal_staff_variate")
    private Map<String, Map<String, String>> aiInternalStaffVariate;


    /**
     * callAssist 开关
     */
    @ConfElement(name = "collectioncore_callassist_switch")
    private Map<String, Boolean> callAssistSwitch;
    /**
     * ai外呼次数统计渠道商配置
     */
    @ConfElement(name = "ai_call_count_channel_codes")
    private String aiCallCountChannelCodes = "linkai,jietongai,kunliai,linkai2";

    /**
     * ai外呼线路汇总是否走缓存 开关
     */
    @ConfElement(name = "ai_call_cnt_input_switch")
    private String aiCallCntInputSwitch;
    /**
     * ai外呼线路汇数据缓存时间 默认30秒
     */
    @ConfElement(name = "ai_call_cnt_input_redis_timeout")
    private Long aiCallCntInputRedisTimeout = 30L;

    @ConfElement(name = "collectioncore_qc_illegal_level")
    private String qualityIllegalLevel = "COLLECTION_QC_ILLEGAL_LEVEL";

    /**
     * NLU 列表
     */
    @ConfElement(name = "ai_sms_nlu_tenent_list")
    private Map<String, Map<String, String>> nluTenentList;
    /**
     * 交互式短信流控配置
     */
    @ConfElement(name = "ai_sms_repay_nlu_config")
    private NluFlowControlConfig repayNluConfig;
    /**
     * 捷通nlu接口配置
     */
    @ConfElement(name = "jietong_nlu_interface_config")
    private JieTongNluInterfaceConfig nluInterfaceConfig;

    /**
     * 交互式短信平台code
     */
    @ConfElement(name = "ai_sms_plan_code")
    private String aiSmsPlanCode;


    @ConfElement(name = "tenent_list")
    private Map<String, String> tenentList;

    @ConfElement(name = "jietong_nlu_org_code")
    private String orgCode;

    /**
     * 交互式短信nlu事件消息code
     */
    @ConfElement(name = "ai_sms_nlu_event_code")
    private String aiSmsNluEventCode;

    /**
     * 电销ai外呼接入机器人平台相关配置项
     */
    @ConfElement(name = "ai_call_config")
    private AiCallConfig aiCallConfig;
    /**
     * 云手机相关配置
     */
    @ConfElement(name = "cloud_work_phone_config")
    private CloudWorkPhoneConfig cloudWorkPhoneConfig;

    /**
     * 客户中心开关
     */
    @ConfElement(name = "collectioncore_customer_card")
    private Integer customerCardSwitch = 1;

    /**
     * AI实验室模型地址
     */
    @ConfElement(name = "collectioncore_tts_server_url")
    private String ttsServerUrl;
    /**
     * AI实验室模型地址
     */
    @ConfElement(name = "fetch_feature_result_max_retry_num")
    private Integer fetchFeatureResultMaxRetryNum = 3;
    /**
     * AI实验室模型地址
     */
    @ConfElement(name = "fetch_feature_result_sleep_time")
    private Long fetchFeatureResultSleepTime = 1000L;


    /**
     * AI实验室缓存应用地址
     */
    @ConfElement(name = "collectioncore_tts_cache_server_url")
    private String ttsCacheServerUrl;


    /**
     * AI实验室合成速率
     */
    @ConfElement(name = "collectioncore_tts_cache_limit")
    private Integer ttsCacheLimit;


    /**
     * AI实验室任务执行耗时
     */
    @ConfElement(name = "collectioncore_tts_cache_job_run_limit")
    private Integer ttsCacheJobRunLimit = 8;



    @ConfElement(name = "collectioncore_ai_bot_agent_dn")
    private String aibotAgentDn;

    @ConfElement(name = "collectioncore_ai_bot_agent_dn_domain")
    private String aibotAgentDnDomain;

    /**
     * 租户支持配置
     */
    @ConfElement(name = "collectioncore_common_tenant_support_conf")
    private TenantSupportConf tenantSupportConf;

    /**
     * 租户密钥配置
     */
    @ConfElement(name = "collectioncore_tenant_appSecret_conf")
    private Map<String, AcTenantSecretConf> tenantSecretConf;

    /**
     * 模版创建不展示的渠道黑名单
     */
    @ConfElement(name = "collectioncore_template_channel_black_list")
    private Map<String, List<String>> templateChannelBlackList;


    /**
     * 贷后手机号获取升级迭代灰度控制
     */
    @ConfElement(name = "collectioncore_aicall_dh_mobile_v2")
    private Integer aiCallDhMobileV2;

    /**
     * 身份管理平台数据资源配置
     */
    @ConfElement(name = "collectioncore_auth_data_source_conf")
    private Map<String, AuthDataSourceConfig> authDataSourceMap;

    /**
     * 租户信息配置
     */
    @ConfElement(name = "collectioncore_tenant_info_conf")
    private Map<String, TenantInfoConfig> tenantInfoConfigMap;

    /**
     * AI赔陪练租户组织映射配置
     */
    @ConfElement(name = "collectioncore_ai_tenant_org_conf")
    private Map<String, List<String>> aiTenantOrgMap;

    /**
     * 节假日配置
     */
    @ConfElement(name = "collectioncore_holiday_conf")
    private List<String> holidayConf;

    /**
     * AI机器人数据权限同步配置
     */
    @ConfElement(name = "collectioncore_sync_aibot_auth_dx")
    private final AiBotAuthConfig aiBotAuthConfig = AiBotAuthConfig.defaultConfig();

    /**
     * 机器人信息接口地址
     */
    @ConfElement(name = "collectioncore_robot_info_url")
    private String robotInfoUrl;

    /**
     * tts参数配置
     */
    @ConfElement(name = "collectioncore_tts_properties_conf")
    private Map<String, Map<String, Object>> ttsPropertiesConf = new HashMap<>();
    /**
     * 音色类型：shuhe、jietong、zijie
     */
    @ConfElement(name = "collectioncore_timbre_type_conf")
    private Map<String,String> timbreType = new HashMap<>();

    /**
     * 身份管理平台数据资源配置映射
     */
    @ConfElement(name = "collectioncore_tenant_data_resource_type_code")
    private String tenantDataResourceTypeCode ;

    /**
     * 租户信息映射配置
     */
    @ConfElement(name = "collectioncore_tenant_mappings")
    private Map<String, TenantInfo> tenantMappings = Maps.newHashMap();


    // 以下新增

    /**
     * aibotengine 迁移到cc 配置中心
     */
    @ConfElement(name = "airobot_voice_config")
    private String  aiRobotConfigTimbreConfig;

    /**
     * aibotengine 迁移到cc 配置中心
     */
    @ConfElement(name = "airobot_role_placeholder_config")
    private Map<String, Map<String, AiRobotRoleConfig>> aiRobotRolePlaceholderConfig;

    /**
     * aibotengine 迁移到cc 配置中心
     */
    @ConfElement(name = "aitask_robot_agent_id_config")
    private Map<String, AiRobotAgentConfigBO> robotAgentIdConfig;

    /**
     * 总结模型
     */
    @ConfElement(name = "airobot_ai_summary_conf")
    private Map<String,Map<String, List<AiRobotConfigsOptionsResp>>> summaryConf;

    /**
     * 供应商列表
     */
    @ConfElement(name = "airobot_ai_platform")
    private Map<String, List<AiRobotConfigsOptionsResp>> platform;

    /**
     * 智能体
     */
    @ConfElement(name = "airobot_ai_agent")
    private Map<String, List<AiRobotConfigsOptionsResp>> agent;

    /**
     * 客服场景版本信息固定智能体
     */
    @ConfElement(name = "airobot_customer_service_agent_id")
    private String customerServiceAgentId;

    /**
     * 测试模板内容 租户加机器人场景（外呼 or 陪练）
     */
    @ConfElement(name = "robot_test_result_template_config")
    private Map<String,List<String>> testTemplate;

    /**
     * 主叫号码
     */
    @ConfElement(name = "robot_test_caller")
    private List<String> robotTestCaller;


    /**
     * 线路前缀
     */
    @ConfElement(name = "robot_test_prefix")
    private List<String> robotTestPrefix;

    /**
     * TTS服务
     */
    @ConfElement(name = "robot_tts_service")
    private List<Map<String,String>> robotTts;

    /**
     * TTS服务使用模型
     */
    @ConfElement(name = "robot_tts_mode")
    private Map<String,List<String>> robotTtsMode;


    /**
     * 使用平台
     */
    @ConfElement(name = "robot_tts_platform")
    private List<String> robotTtsPlatform;

    /**
     * 支持语言
     */
    @ConfElement(name = "robot_tts_language")
    private Map<String,String> robotTtsLanguage;

    /**
     * 租户映射
     */
    @ConfElement(name = "robot_tenant_convert")
    private Map<String,String> robotTenantConvert;

    /**
     * 贷后接通率统计窗口大小（分钟）— REQ-34649
     * <p>取值范围：1-60 之间且能整除 60 的正整数。读 DH RT key 时按此窗口计算 slot。
     * <p>用于贷后 AI 入口（DhAiCallTaskFlowPeakShavingListener / AiCallSendProcess / 短信等 3 个入口）：
     *    需与 collection 采集端的 dh_rate_window_minutes 保持一致。
     */
    @ConfElement(name = "dh_rate_window_minutes")
    private Integer dhRateWindowMinutes = 60;

    /**
     * 电销接通率统计窗口大小（分钟）— REQ-34649
     * <p>取值范围：1-60 之间且能整除 60 的正整数。读 DX RT key 时按此窗口计算 slot。
     * <p>用于电销 AI 入口（DxAiCallService）：需与 telmarketcore 采集端的 dx_rate_window_minutes 保持一致。
     */
    @ConfElement(name = "dx_rate_window_minutes")
    private Integer dxRateWindowMinutes = 60;

    /**
     * 小脑（Cerebellum）API Base URL
     */
    @ConfElement(name = "collectioncore_cerebellum_base_url")
    private String cerebellumBaseUrl;

    /**
     * 大脑（Brain）API Base URL
     */
    @ConfElement(name = "collectioncore_brain_base_url")
    private String brainBaseUrl;

    /**
     * kafka相关参数
     */
    @ConfElement(name = "collectioncore_producer_config")
    private Map<String,String> kafkaConf;

    /**
     * 执行时间线 Job 每批查询上限
     */
    @ConfElement(name = "execution_timeline_batch_limit")
    private Integer executionTimelineBatchLimit = 200;

    /**
     * 执行时间线 Job 逾期补偿阈值（分钟），planned_time 超过此时间仍为 PENDING 的节点视为逾期，需补偿处理
     */
    @ConfElement(name = "execution_timeline_overdue_minutes")
    private Integer executionTimelineOverdueMinutes = 5;
    /**
     * ai模板参数配置
     */
    @ConfElement(name = "collectioncore_ai_template_params_config")
    private  AiCallTemplateParamsConfig aiCallTemplateParamsConfig = new AiCallTemplateParamsConfig();

    /**
     * 执行时间线 Error 补偿重试次数阈值，超过则标记为 CANCELLED
     */
    @ConfElement(name = "execution_timeline_retry_limit")
    private Integer executionTimelineRetryLimit = 3;

    /**
     * 决策 API 日志 Error 补偿每批查询上限
     */
    @ConfElement(name = "decision_api_error_batch_limit")
    private Integer decisionApiErrorBatchLimit = 200;

    /**
     * 决策 API 日志 Error 补偿重试次数阈值，超过则标记为 CANCELLED
     */
    @ConfElement(name = "decision_api_retry_limit")
    private Integer decisionApiRetryLimit = 3;

    /**
     * 小脑回调超时阈值（分钟），消费 Kafka 消息时与 actual_time 对比，超过则跳过处理
     */
    @ConfElement(name = "decision_callback_timeout_minutes")
    private Integer decisionCallbackTimeoutMinutes = 10;

    /**
     * ai策略动作准入网关配置
     */
    @ConfElement(name = "collectioncore_ai_action_config")
    private AiDecisionActionConfig aiDecisionActionConfig = new AiDecisionActionConfig();

    /**
     * 大脑案件初始化 Job 前置检查轮询间隔（秒）
     */
    @ConfElement(name = "brain_case_init_job_poll_interval_seconds")
    private Integer brainCaseInitJobPollIntervalSeconds = 60;
    /**
     * 客服文本机器人-常见问题配置（按租户区分）
     * key: 租户标识, value: CommonQuestionVo
     */
    @ConfElement(name = "airobot_text_common_questions")
    private Map<String, CommonQuestionVo> commonQuestionConfig;

    /**
     * 大脑案件初始化 Job 每批导入案件数
     */
    @ConfElement(name = "brain_case_init_job_case_batch_size")
    private Integer brainCaseInitJobCaseBatchSize = 10;

    /**
     * 大脑案件初始化 Job 重试次数
     */
    @ConfElement(name = "brain_case_init_job_retry_limit")
    private Integer brainCaseInitJobRetryLimit = 3;


    /**
     * 大脑 Schedule 初始化 Job 分片总数
     */
    @ConfElement(name = "brain_schedule_init_job_sharding_total")
    private Integer brainScheduleInitJobShardingTotal = 10;

    /**
     * 大脑 Schedule 初始化 Job 前置检查轮询间隔（秒）
     */
    @ConfElement(name = "brain_schedule_init_job_poll_interval_seconds")
    private Integer brainScheduleInitJobPollIntervalSeconds = 60;

    /**
     * 大脑 ready 截止时间，格式 HH:mm
     */
    @ConfElement(name = "brain_schedule_init_job_ready_deadline_time")
    private String brainScheduleInitJobReadyDeadlineTime = "04:30";

    /**
     * 大脑 Schedule 初始化 Job 每批处理案件数
     */
    @ConfElement(name = "brain_schedule_init_job_case_schedule_qps")
    private Integer brainScheduleInitJobCaseScheduleQps = 200;


    /**
     * 大脑 Schedule 接口连接超时时间（毫秒）
     */
    @ConfElement(name = "brain_schedule_init_job_connect_timeout_ms")
    private Integer brainScheduleInitJobScheduleConnectTimeoutMs = 5000;

    /**
     * 大脑 Schedule 接口读取超时时间（毫秒）
     */
    @ConfElement(name = "brain_schedule_init_job_schedule_socket_timeout_ms")
    private Integer brainScheduleInitJobScheduleSocketTimeoutMs = 60000;

    /**
     * 大脑 Schedule 接口连接池获取超时时间（毫秒）
     */
    @ConfElement(name = "brain_schedule_init_job_connection_request_timeout")
    private Integer brainScheduleInitJobScheduleConnectionRequestTimeoutMs = 5000;

    /**
     * 大脑 Schedule 初始化 Job 重试次数
     */
    @ConfElement(name = "brain_schedule_init_job_retry_limit")
    private Integer brainScheduleInitJobRetryLimit = 3;

    /**
     * 大脑 Schedule 初始化 Job 是否允许降级
     */
    @ConfElement(name = "brain_schedule_init_job_enable_fallback")
    private Boolean brainScheduleInitJobEnableFallback = true;

    /**
     * 大脑 Schedule 初始化 Job 是否允许默认保守策略
     */
    @ConfElement(name = "brain_schedule_init_job_default_schedule_enabled")
    private Boolean brainScheduleInitJobDefaultConservativeScheduleEnabled = true;

    /**
     * 大脑 Schedule 初始化 Job 默认保守策略 action_schedule 配置
     */
    @ConfElement(name = "brain_schedule_init_job_default_action_schedule")
    private String brainScheduleInitJobDefaultConservativeActionScheduleJson = "[{\"planned_time\":\"10:00:00\",\"action_type\":\"SEND_SMS\",\"reasoning\":\"默认保守策略-发送催收短信\"}]";

    public Integer getBrainInitJobShardingTotal() {
        return brainScheduleInitJobShardingTotal;
    }

    public Integer getBrainInitJobPollIntervalSeconds() {
        return brainScheduleInitJobPollIntervalSeconds;
    }

    public String getBrainInitJobReadyDeadlineTime() {
        return brainScheduleInitJobReadyDeadlineTime;
    }

    public Integer getBrainInitJobCaseBatchLimit() {
        return brainScheduleInitJobCaseScheduleQps;
    }

    public Boolean getBrainInitJobEnableFallback() {
        return brainScheduleInitJobEnableFallback;
    }

}
