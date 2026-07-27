package cn.caijiajia.themis.infrastructure.config;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.themis.domain.config.*;
import cn.caijiajia.themis.dto.vo.system.DictVO;
import com.google.common.collect.ImmutableMap;
import lombok.Getter;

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
     * Oss配置
     */
    @ConfElement(name = "themis_oss_config")
    private final OssConfig ossConfig = OssConfig.defaultConfig();
    /**
     * DP配置
     */
    @ConfElement(name = "themis_dp_config")
    private final DpOssConfig dpOssConfig = DpOssConfig.defaultConfig();
    /**
     * Job配置
     */
    @ConfElement(name = "themis_job_config")
    private final JobConfig jobConfig = JobConfig.defaultConfig();
    /**
     * 加密Key配置
     */
    @ConfElement(name = "themis_secret_key_config")
    private final SecretKeyConfig secretKeyConfig = SecretKeyConfig.defaultConfig();
    /**
     * Url拦截配置
     */
    @ConfElement(name = "themis_filter_config")
    private final UrlFilterConfig urlFilterConfig = UrlFilterConfig.defaultConfig();
    /**
     * 登录配置
     */
    @ConfElement(name = "themis_login_config")
    private final LoginConfig loginConfig = LoginConfig.defaultConfig();
    /**
     * HttpClient Api调用配置
     */
    @ConfElement(name = "themis_http_client_api_config")
    private Map<String, HttpClientApiConfig> httpClientApiConfigMap;
    /**
     * Http手动重试次数
     */
    @ConfElement(name = "themis_http_retry_times")
    private Integer httpRetryTimes = 3;

    /**
     * 法诉sftp文件配置
     */
    @ConfElement(name = "themis_sftp_file_config")
    private Map<String, Object> sftpFileConfig;
    /**
     * 案件配置
     */
    @ConfElement(name = "themis_case_config")
    private ThemisCaseConfig themisCaseConfig = new ThemisCaseConfig();
    /**
     * 法诉材料sftp推送
     */
    @ConfElement(name = "themis_sftp_push_config")
    private LawSftpPushConfig lawSftpPushConfig = new LawSftpPushConfig();
    /**
     * 资处材料sftp推送
     */
    @ConfElement(name = "themis_asset_sftp_push_config")
    private AssetSftpPushConfig assetSftpPushConfig = new AssetSftpPushConfig();
    /**
     * 扣款渠道
     */
    @ConfElement(name = "ares_repayChannel")
    private Map<String, String> repayChannel = new HashMap<>();
    /**
     * 资金基本信息配置
     */
    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartnerConfig = new HashMap<>();
    /**
     * 凭证桶名字
     */
    @ConfElement(name = "aresplus_cert_bucket_name")
    private String certBucketName="lattebank-bankgateway-sit";
    /**
     * 协议生成桶名字
     */
    @ConfElement(name = "aresplus_contract_bucket_name")
    private String contractBucketName="lattebank-contract-sit";
    /**
     * 协议获取桶名字
     */
    @ConfElement(name = "aresplus_contract_recon_bucket_name")
    private String contractReconBucketName="lattebank-messagecenter-sit";
    @ConfElement(name = "themis_case_progress_map")
    private Map<String, List<String>> caseProgressMap = new HashMap<>();
    /**
     * 债权主体信息配置
     */
    @ConfElement(name = "themis_transfer_subject_info_config")
    private Map<String,TransferSubjectConfig> transferSubjectInfoConfigMap = new HashMap<>();
    /**
     * 协议生成配置
     */
    @ConfElement(name = "themis_contract_config")
    private ContractConfig contractConfig = new ContractConfig();
    /**
     * 资处协议生成配置
     */
    @ConfElement(name = "themis_asset_contract_config")
    private AssetContractConfig assetContractConfig = new AssetContractConfig();
    /**
     * 短信发送配置
     */
    @ConfElement(name = "themis_sms_send_config")
    private SmsSendConfig smsSendConfig = new SmsSendConfig();
    /**
     * 协商还款首期还款日期限制
     */
    @ConfElement(name = "themis_consult_first_pay_date_num_limit")
    private Integer consultFirstPayDateNumLimit=30;
    /**
     * 协商还款占未还本金比例阈值，控制创建审批单类型 单批 or 双批
     */
    @ConfElement(name = "themis_consult_amt_proportion_limit")
    private String consultAmtProportionLimit="0.8000";

    /**
     * 法诉可见的审批类型
     */
    @ConfElement(name = "themis_apply_category_config")
    private List<String> applyCategories = Collections.singletonList("LAW_LEAVE_CASE");
    /**
     * excel数据条数限制
     */
    @ConfElement(name = "excel_data_count_limit")
    private Integer excelDataCountLimit=5000;
    /**
     * 批量保存数据库每次条数限制
     */
    @ConfElement(name = "batch_save_data_limit")
    private Integer batchSaveDataLimit=50;
    /**
     * 观远配置
     */
    @ConfElement(name = "themis_guanbi_config")
    private GuanbiConfig guanbiConfig = GuanbiConfig.defaultConfig();

    /**
     * 批量打标大小（关联AO配置）
     */
    @ConfElement(name = "accountingoperatioin_tag_batch_cfg")
    private Map<String, Object> tagBatchConfig = ImmutableMap.of("uploadSize", 20000, "queryBatchSize", 500, "batchTagSize", 100);
    /**
     * 补偿打标结果大小
     */
    @ConfElement(name = "themis_tag_compensate_size")
    private Integer tagCompensateSize = 500;

    /**
     * 工单任务摘要
     */
    @ConfElement(name = "aresplus_work_order_task_type")
    public List<DictVO> workOrderTaskType;
    /**
     * 工单审批结果
     */
    @ConfElement(name = "aresplus_work_order_audit_status")
    public List<DictVO> workOrderAuditStatus;
    /**
     * 工单状态
     */
    @ConfElement(name = "aresplus_work_order_status")
    public List<DictVO> workOrderStatus;
    /**
     * 补偿打标结果大小
     */
    @ConfElement(name = "themis_oss_maxKeys")
    private Integer themisOssMaxKeys = 500;

    /**
     * 调解规则码分案错误次数
     */
    @ConfElement(name = "themis_med_decision_error_num")
    private Integer medDecisionErrorNum = 5;
    /**
     * 调解立案错误次数
     */
    @ConfElement(name = "themis_med_filing_error_num")
    private Integer medFilingErrorNum = 1;
    /**
     * 调解案号序列key
     */
    @ConfElement(name = "themis_med_serial_code")
    private Map<String, String> medSerialCode = new HashMap<>(0);
    /**
     * 调解案号模板
     */
    @ConfElement(name = "themis_med_serial_templ")
    private Map<String, String> medSerialTempl = new HashMap<>(0);
    /**
     * 调解截止日期
     */
    @ConfElement(name = "themis_med_expiry_day_num")
    private Integer medExpiryDayNum = 10;
    /**
     * 调解案件分案规则码配置（by渠道）
     */
    @ConfElement(name = "themis_case_distribute_rule_map")
    private Map<String, List<String>> caseDistributeRuleMap = new HashMap<>();
    /**
     * 调解策略业务key
     */
    @ConfElement(name = "thmeis_med_decision_biz_key")
    public String medDecisionBizKey = "PF-collectionSys-2024-08-121723427731027";
    /**
     * 短信验证码模板
     */
    @ConfElement(name = "themis_vcode_template")
    private VcodeTemplateConfig vcodeTemplateConfig = new VcodeTemplateConfig();

    /**
     * 资处批次出让Bpm配置
     */
    @ConfElement(name = "themis_asset_batch_sold_bpm")
    private AssetBatchSoldBpmConfig assetBatchSoldBpmConfig;

    @ConfElement(name = "themis_asset_special_batch_no")
    private List<String> themisAssetSpecialBatchNo;
    /**
     * 调解案件策略结案配置
     */
    @ConfElement(name = "themis_case_strategy_resolved_config")
    private CaseStrategyResolvedConfig caseStrategyResolvedConfig = CaseStrategyResolvedConfig.defaultConfig();

    @ConfElement(name = "themis_arb_case_progress_map")
    private Map<String, List<String>> caseArbProgressMap = new HashMap<>();
    /**
     * bucketName
     */
    @ConfElement(name = "duyan_bucket_name")
    public String duyanBucketName;
    /**
     * hecc
     */
    @ConfElement(name = "hecc_bucket_name")
    public String heccBucketName="lattebank-callcenteraudio-sit";

    /**
     * 短信验证码模板版本2
     */
    @ConfElement(name = "themis_vcode_template_version2")
    private List<VcodeTemplateConfig> vcodeTemplateConfig2 = new ArrayList<>();

    /**
     * 案件一次性分配大小
     */
    @ConfElement(name = "themis_case_allot_size")
    private Integer caseAllotSize = 20000;
}