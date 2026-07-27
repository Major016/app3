package cn.caijiajia.aresplus.application.config;

import cn.caijiajia.aresplus.domain.bo.FQZCodeConfig;
import cn.caijiajia.aresplus.domain.bo.ManualDeductConfigBo;
import cn.caijiajia.aresplus.domain.bo.PersonManagementTaskConfigBo;
import cn.caijiajia.aresplus.domain.bo.approval.ApprovalMsgConfig;
import cn.caijiajia.aresplus.domain.bo.config.*;
import cn.caijiajia.aresplus.dto.common.DictDTO;
import cn.caijiajia.aresplus.dto.common.NotaryRepayQueryDTO;
import cn.caijiajia.aresplus.dto.common.ReductionTimeWinDTO;
import cn.caijiajia.aresplus.dto.common.WorkOrderReminderDTO;
import cn.caijiajia.aresplus.dto.model.NotaryConfigInfo;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.google.common.collect.Maps;
import lombok.Getter;
import org.assertj.core.util.Lists;

import java.util.*;

/**
 * Configs
 *
 * @author shijianpeng
 */
@AppConf
@Getter
public class Configs {
    /**
     * 停催规则码
     */
    @ConfElement(name = "aresplus_stop_urging_role_codes")
    private List<String> aresRuleCodes;
    /**
     * 风险调额账户类型配置
     */
    @ConfElement(name = "aresplus_risk_adjustment_amount_businessType")
    private List<DictDTO> riskAdjustmentAmountBusinessType = Collections.emptyList();
    /**
     * 风险调额调额场景配置
     */
    @ConfElement(name = "aresplus_risk_adjustment_amount_scene")
    private List<DictDTO> riskAdjustmentAmountScene = Collections.emptyList();
    /**
     * 风险调额调整额度类型配置
     */
    @ConfElement(name = "aresplus_risk_adjustment_amount_adjustLimitType")
    private List<DictDTO> riskAdjustmentAmountAdjustLimitType = Collections.emptyList();
    /**
     * 风险调额调整方向配置
     */
    @ConfElement(name = "aresplus_risk_adjustment_amount_changeType")
    private List<DictDTO> riskAdjustmentAmountChangeType = Collections.emptyList();
    /**
     * HttpClient Api调用配置
     */
    @ConfElement(name = "aresplus_http_client_api_config")
    private Map<String, HttpClientApiConfigDTO> httpClientApiConfigMap;
    /**
     * 登录配置
     */
    @ConfElement(name = "aresplus_login_config")
    private final LoginConfig loginConfig = LoginConfig.defaultConfig();
    /**
     * 规则配置
     */
    @ConfElement(name = "aresplus_rule_config_map")
    private Map<String, Map<String, Object>> ruleConfigMap;


    /**
     * 人员管理任务配置
     */
    @ConfElement(name = "aresplus_person_mgm_task_config")
    private PersonManagementTaskConfigBo personManagementTaskConfigBo = new PersonManagementTaskConfigBo();

    /**
     * 班表模板位置
     */
    @ConfElement(name = "aresplus_person_mgm_user_excel_download")
    private Map<String, String > excelUserFileMap = new HashMap<>();

    /**
     * 人员管理任务配置
     */
    @ConfElement(name = "aresplus_person_mgm_person_excel_download")
    private Map<String, String > excelPersonFileMap = new HashMap<>();

    /**
     * 全量扣款配置
     */
    @ConfElement(name = "aresplus_manual_deduct_config")
    private ManualDeductConfigBo manualDeductConfigBo = new ManualDeductConfigBo();

    /**
     * 反欺诈名单code
     */
    @ConfElement(name = "ares_fqz_code_config")
    public List<FQZCodeConfig> aresFQZCodeConfig = new ArrayList<>();

    /**
     * 短信模板联系人类型
     */
    @ConfElement(name = "aresplus_sms_template_type")
    public List<String> aresPlusSmsTemplateType = Lists.newArrayList();


    /**
     * 短信模板业务key
     */
    @ConfElement(name = "aresplus_sms_template_biz_key")
    public String smsTemplateBizKey = "PF-collectionSys2023-08-111691721159209";

    /**
     * 供应商接口映射
     */
    @ConfElement(name = "aresplus_channel_api_mapping")
    private Map<String, Map<String, String>> channelApiMapping;

    /**
     * 速猿外网访问网关配置
     */
    @ConfElement(name = "egress_aresplus_record_upload")
    private Map<String, String> egressHost;

    /**
     * 渠道回调beanName映射
     */
    @ConfElement(name = "aresplus_call_back_beanName_mapping")
    private Map<String, String> callBackBeanNameMapping;

    /**
     * 速猿回调地址
     */
    @ConfElement(name = "aresplus_notifyUrl")
    private String notifyUrl;


    /**
     * 锁单停催天数
     */
    @ConfElement(name = "aresplus_collection_lock_day")
    private Integer collectionLockDay=1;

    /**
     * 公证查询还款信息循环次数+单次查询数量
     */
    @ConfElement(name = "aresplus_notary_query_repay_count")
    private NotaryRepayQueryDTO notaryQueryRepayCount = new NotaryRepayQueryDTO();


    /**
     * 公证oss文件上传下载开关
     */
    @ConfElement(name = "aresplus_notary_oss_switch")
    private String notaryOssSwitch="close";

    /**
     * 协议桶名字
     */
    @ConfElement(name = "aresplus_contract_bucket_name")
    private String contractBucketName="lattebank-contract-sit";

    /**
     * 协议桶名字
     */
    @ConfElement(name = "aresplus_contract_recon_bucket_name")
    private String contractReconBucketName="lattebank-messagecenter-sit";

    /**
     * 公证电子直贷账单模版号
     */
    @ConfElement(name = "aresplus_notary_ebill_tempcode_zd")
    private String ebillZdTempcode="fqgz_dzzd_zd";

    /**
     * 公证电子融担账单模版号
     */
    @ConfElement(name = "aresplus_notary_ebill_tempcode_rd")
    private String ebillRdTempcode="fqgz_dzzd_rd";

    /**
     * 执行过期月数
     */
    @ConfElement(name = "aresplus_notary_execute_expire_month")
    private Integer notaryExecuteExpireMonth =1;


    /**
     * 协议类型
     */
    @ConfElement(name = "aresplus_notary_business_mode")
    private String notaryBusinessMode ="LOAN";

    /**
     * 凭证桶名字
     */
    @ConfElement(name = "aresplus_cert_bucket_name")
    private String certBucketName="lattebank-bankgateway-sit";

    /**
     * 公证配置
     */
    @ConfElement(name = "aresplus_notary_config_info")
    private NotaryConfigInfo notaryConfigInfo = new NotaryConfigInfo();
    /**
     * 订单code对应速猿产品id
     */
    @ConfElement(name = "aresplus_notary_product_config")
    private Map<String,String> notaryProductConfig = new HashMap<>();
    /**
     * 公证特征的key
     */
    @ConfElement(name = "aresplus_notary_order_label")
    private String notaryOrderNoLableKey="off_stg_ord_zd_rd_label_dp";
    /**
     * 公证特征的key: 订单维度【赋强公证-贷中】含【融担场景】【直贷场景】
     */
    @ConfElement(name = "aresplus_notary_loaning_order_label")
    private String notaryLoaningOrderNoLabelKey = "off_stg_ord_zd_rd_label_dp";
    /**
     * 公证最大停催天数
     */
    @ConfElement(name = "aresplus_max_notary_stop_day")
    private Integer maxNotaryStopDay=30;
    /**
     * 催收案件记录批量大小
     */
    @ConfElement(name = "aresplus_case_info_record_batch_size")
    private Integer caseInfoRecordBatchSize = 500;
    /**
     * 公证特征的key
     */
    @ConfElement(name = "reduction_launch_timeout")
    private Integer reductionLaunchTimeout= 1500;

    /**
     * 减免时间窗口
     */
    @ConfElement(name = "aresplus_reduction_time_window")
    public ReductionTimeWinDTO reductionTimeWin;

    /**
     * 减免文件来源
     */
    @ConfElement(name = "aresplus_reduction_file_source")
    public List<String> fileSourceList = Lists.newArrayList();
    /**
     * 协商还款
     */
    @ConfElement(name = "aresplus_negotiate_config")
    private NegotiateConfig negotiateConfig = NegotiateConfig.defaultConfig();

    /**
     * 催收html文件类型
     */
    @ConfElement(name = "collectioncore_html_outbound_object_key")
    public Map<String,String> phoneTypeMap = Maps.newHashMap();

    /**
     * 智能辅助
     */
    @ConfElement(name = "aresplus_ai_assist_suplier")
    public List<String> aiAssistSuplier = Arrays.asList("jietongai");

    /**
     * 智能辅助执行次数
     */
    @ConfElement(name = "aresplus_ai_assist_execute_num")
    private Integer aiAssistExecuteNum =10;

    /**
     * 智能辅助执行失败次数
     */
    @ConfElement(name = "aresplus_ai_assist_execute_fail_num")
    private Integer aiAssistExecuteFailNum =5;


    /**
     * 智能辅助业务key
     */
    @ConfElement(name = "aresplus_ai_assist_biz_key")
    public String aiAssistBizKey = "PF-collectionSys2023-12-041701675787407";

    /**
     * 缓存配置
     */
    @ConfElement(name = "aresplus_cache_config")
    private Map<String, CacheConfig> cacheConfigMap = new HashMap<>(0);

    /**
     * 减免配置
     */
    @ConfElement(name = "aresplus_reduction_config")
    private ReductionConfig reductionConfig = ReductionConfig.defaultConfig();
    /**
     * 审批消息配置
     */
    @ConfElement(name = "aresplus_approval_msg_config")
    private ApprovalMsgConfig approvalMsgConfig = ApprovalMsgConfig.defaultConfig();
    /**
     * 订单标签过滤配置
     */
    @ConfElement(name = "aresplus_order_tag_type_filter")
    public OrderTagTypeFilterConfig orderTagTypeFilterConfig = OrderTagTypeFilterConfig.defaultConfig();
    /**
     * 回购资金标识
     */
    @ConfElement(name = "aresplus_pre_status_funds")
    public Map<String, FundBackConfig> aresPreStatusFunds = new HashMap<>();

    /**
     * 水平越权开关
     */
    @ConfElement(name = "ares_horizontal_auth_switch")
    private Integer horizontalAuthSwitch = 1;
    /**
     * 通用的AES密钥
     */
    @ConfElement(name = "aresplus_common_aes_key")
    public String commonAesKey = "Twf20Eon/y9bapKm6tW7vw==";
    /**
     * 通用的Md5盐
     */
    @ConfElement(name = "aresplus_common_md5_key")
    public String commonMd5Key = "zsS5/tX1nrIy6byn064VWH+yqiJbrPNy";
    /**
     * XSS脚本配置
     */
    @ConfElement(name = "aresplus_xss_filter_key")
    public List<String> xssFilterKey = Arrays.asList("<script>", "<iframe>", "<a>");

    /**
     * 资信产品开关
     */
    @ConfElement(name = "ares_credit_contact_flag")
    private String aresCreditContact = "open";

    /**
     * 资信产品授权Token
     */
    @ConfElement(name = "ares_credit_token")
    private String creditToken = "";

    /**
     * 号码平台灰度角色
     */
    @ConfElement(name = "ares_phone_platform_role")
    private Long aresPhonePlatformRole;

    /**
     * 号码平台映射表
     */
    @ConfElement(name = "ares_phone_relation_mapping")
    private HashMap<String, String> aresPhoneRelationMapping;

    /**
     * ares号码社会关系映射
     */
    @ConfElement(name = "ares_phone_social_relation_mapping")
    private HashMap<String, String> aresPhoneSocialRelationMapping;

    /**
     * 资信号码标签
     */
    @ConfElement(name = "ares_credit_mobile_status")
    private Map<String, String> creditMobileStatus = new HashMap<>();

    /**
     * 直辖市
     */
    @ConfElement(name = "ares_municipality")
    public List<String> aresMunicipality= new ArrayList<>();

    /**
     * 联系人名称替换特殊字符
     */
    @ConfElement(name = "ares_person_contact_special_symbols")
    public List<String> aresPersonContactSpecialSymbols = new ArrayList<>();

    /**
     * 列表中心开关
     */
    @ConfElement(name = "ares_list_hub_flag")
    private String aresListHubTag = "open";
    /**
     * 列表中心联系人
     */
    @ConfElement(name = "ares_list_hub_tag_contact")
    private String aresListHubTagContact="G202301091";
    /**
     * 特殊场景开关
     */
    @ConfElement(name = "ares_feature_scene_flag")
    private String aresFeatureScene = "open";

    /**
     * 公证执行特殊配置
     */
    @ConfElement(name = "ares_notary_execute_special")
    private Map<String, String> notaryExecuteSpecial = new HashMap<>(0);

    /**
     * 工单任务摘要
     */
    @ConfElement(name = "aresplus_work_order_task_type")
    public List<DictDTO> workOrderTaskType;
    /**
     * 工单审批结果
     */
    @ConfElement(name = "aresplus_work_order_audit_status")
    public List<DictDTO> workOrderAuditStatus;
    /**
     * 工单状态
     */
    @ConfElement(name = "aresplus_work_order_status")
    public List<DictDTO> workOrderStatus;
    /**
     * 法诉、资处案件公司Code魔方key
     */
    @ConfElement(name = "aresplus_themis_case_company_code_magic_key")
    private String themisCaseCompanyCodeMagicKey = "rt_usr_company_code";
    /**
     * 反委托案件公司Code特征key
     */
    @ConfElement(name = "aresplus_themis_counter_delegation_feature_key")
    private String counterDelegationFeatureKey = "";
    /**
     * 工单资源映射
     */
    @ConfElement(name = "ares_work_order_resource_mapping")
    private Map<String, Long> aresWorkOrderResourceMapping;
    /**
     * 工单提示频率
     */
    @ConfElement(name = "ares_work_order_reminder")
    private Map<String, WorkOrderReminderDTO> aresWorkOrderReminder = new HashMap<>();
    /**
     * aresPlus文件上传场景类型对应oss桶地址
     */
    @ConfElement(name = "aresplus_oss_path_file_category")
    private Map<String, String> aresplusOssPathFileCategory;
    /**
     * 用户证件照图片压缩配置
     */
    @ConfElement(name = "aresplus_user_id_photo_image_compress_config")
    private ImageCompressConfig userIdPhotoImageCompressConfig = ImageCompressConfig.defaultConfig();
    /**
     * 租户uid
     */
    @ConfElement(name = "aresplus_tenant_uid_no_key")
    public String tenantUidNoKey="TENANT_UID_NO";

    /**
     * 案件归属类型，输入项key
     */
    @ConfElement(name = "aresplus_case_attribution_type")
    public String caseAttributionTypeFeatureKey = "rt_usr_case_attribution_type";

    /**
     * 贷后投诉处理工单支持的投诉分类
     */
    @ConfElement(name = "customerportal_complaint_workOrder_cuishou")
    public Map<String, String> complaintDealSupportComplaintTypes = new HashMap<>();

    /**
     * 贷后投诉处理工单特殊支持的渠道分类
     */
    @ConfElement(name = "aresplus_work_order_special_channel")
    public Set<String> workOrderSpecialChannels = new HashSet<>(Arrays.asList("资方转办", "重渠转办", "API转办"));

    /**
     * 质检客服工单 流程质检项+语义点
     */
    @ConfElement(name = "ares_qa_work_order_process_and_label")
    private List<String> aresQAWorkOrderProcessAndLabel = new ArrayList<>();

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
    public String aresShowNumberStrategyKey;

    /**
     * aresplus_number_strategy_thread_count
     */
    @ConfElement(name = "aresplus_number_strategy_thread_count")
    public Integer aresplusNumberStrategyThreadCount = 2;

    /**
     * ares_number_strategy_timeout
     */
    @ConfElement(name = "ares_number_strategy_timeout")
    public Integer aresNumberStrategyTimeout = 1;

    /**
     * ares_number_strategy_redis_time
     */
    @ConfElement(name = "ares_number_strategy_redis_time")
    public Integer aresNumberStrategyRedisTime = 10;

    /**
     * 催收达成客户管制码
     */
    @ConfElement(name = "collection_achieve_block_code")
    private List<String> collectionAchieveBlockCode = new ArrayList<>();

    /**
     * yixun_stop_url
     */
    @ConfElement(name = "ares_yixun_stop_url")
    public String yixunStopUrl="/api/v2/service/ssg/callback/stop/";

    /**
     * 客服工单转派
     */
    @ConfElement(name = "ares_work_order_transfer") //客服工单转派
    public Map<String, Long> aresWorkOrderTransfer;

    /**
     * 质检工单创建事件code quality_ent_suc
     */
    @ConfElement(name = "quality_create_event_code")
    public String qualityCreateEventCode = "quality_ent_suc";

    /**
     * bucketName
     */
    @ConfElement(name = "duyan_bucket_name")
    public String duyanBucketName;

    /**
     * 人脸识别配置
     */
    @ConfElement(name = "aresplus_face_recognize_config")
    private FaceRecognizeConfig faceRecognizeConfig = FaceRecognizeConfig.defaultConfig();
    /**
     * es查询灰度开关
     */
    @ConfElement(name = "aresplus_es_gray_config")
    private String esGrayConfig = CommonFlag.NO.name();

    /**
     * 号码策略化部分失败时的redis时长
     */
    @ConfElement(name = "aresplus_number_strategy_part_fail_redis_time")
    private Integer aresplusNumberStrategyPartFailRedisTime = 5;

    /**
     * 人脸相似度接口
     */
    @ConfElement(name = "ai_photo_similarity_url")
    private String aiPhotoSimilarityUrl;

    /**
     * 阿里云sso账号关联
     */
    @ConfElement(name = "alicloud_sso_path_account_correlation")
    public Map<String, String> alicloudSsoPathAccountCorrelation = new HashMap<>();
    /**
     * 协商还款首期还款日期限制
     */
    @ConfElement(name = "ares_consult_first_pay_date_num_limit")
    private Integer consultFirstPayDateNumLimit = 30;
    /**
     * 工单会话类型
     */
    @ConfElement(name = "aresplus_work_order_session_type")
    private Map<String, String> workOrderSessionType = new HashMap<>();

    /**
     * aresplus_sms_record_history_day
     */
    @ConfElement(name = "aresplus_sms_record_history_day")
    private Integer smsRecordHistoryDay = -60;
    /**
     * 批量提交SQL条数
     */
    @ConfElement(name = "aresplus_sql_batch_size")
    private Integer sqlBatchSize = 500;

    /**
     * 号码策略化字段 "answerCount","callCount","callMax" 顺序不能变
     */
    @ConfElement(name = "aresplus_number_strategy_fields")
    private List<String> numberStrategyFields = new ArrayList<>(Arrays.asList("answer_count","call_count","call_max"));;
    /**
     * 呼叫记录历史天数
     */
    @ConfElement(name = "ares_call_record_history_day")
    private Integer aresCallRecordHistoryDay = -60;

    /**
     * 失联修复报送校验 经营计划：即校验是否可以发起失联修复
     */
    @ConfElement(name = "aresplus_lost_contact_repair_config")
    private String lostContactRepairConfig;
}
