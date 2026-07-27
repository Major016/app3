package cn.caijiajia.aresjob.configuration;

import cn.caijiajia.aresjob.config.DpOssConfig;
import cn.caijiajia.aresjob.config.JobConfig;
import cn.caijiajia.aresjob.model.AiToManualDistributeDTO;
import cn.caijiajia.aresjob.model.InnerssoConfigDTO;
import cn.caijiajia.aresplus.domain.bo.config.FaceRecognizeConfig;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.copilot.common.req.FeatureComputeRequest;
import lombok.Getter;
import org.apache.commons.compress.utils.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Configs.
 */
@AppConf
@Getter
public class Configs {

    /**
     * 分案并发处理线程数、批量案件数配置
     */
    @ConfElement(name = "ares_case_decision_biz_key_zxxj")
    private Map<String,String> aresCaseDecisionBizKeyZxxj;

    @ConfElement(name = "ares_case_decision_failed_limit")
    private Integer caseDecisionFailedLimit = 10;


    /**
     * 需要过滤的规则码信息
     */
    @ConfElement(name = "ares_exclude_rule_code")
    private List<String> needExcludeRuleCodes;

    /**
     * The Phone type convert map.
     */
    @ConfElement(name = "ares_phone_type_convert_map")
    public Map<String, String> phoneTypeConvertMap;

    @ConfElement(name = "ares_batch_update_uid_job_split_num")
    private Integer aresBatchUpdateUidJobSplitNum = 100;

    @ConfElement(name = "ares_batch_update_uid_job_limit")
    private Integer aresBatchUpdateUidJobLimit = 100;

    @ConfElement(name = "ares_batch_update_uid_job_time_limit")
    private Integer aresBatchUpdateUidJobTimeLimit = 5;
    @ConfElement(name = "ares_sequence_key")
    private String aresSequenceKey;

    @ConfElement(name = "ares_ext_info_sync_job_split_num")
    private Integer aresExtInfoSyncJobSplitNum = 100;

    @ConfElement(name = "aresjob_big_table_min_day")
    private Integer aresJobBigTableMinDay=-60;


    @ConfElement(name = "ares_case_handle_top_case")
    private String aresCaseHandleTopCase = "14";

    /**
     * 人案算法差额率
     */
    @ConfElement(name = "ares_case_handle_differenceRate")
    private String aresCaseHandleDifferenceRate = "10";

    /**
     * 人案差额率查询最大次数
     */
    @ConfElement(name = "ares_loop_max_count")
    private Long aresLoopMaxCount = 10l;
    /**
     * Ares自动登出配置
     */
    @ConfElement(name = "ares_auto_logout_config")
    private AresAutoLogoutConfig aresAutoLogoutConfig = AresAutoLogoutConfig.defaultConfig();

    /**
     * 新老算法开关
     */
    @ConfElement(name = "ares_allocation_config")
    public String aresAllocationConfig = "1";
    /**
     * 租户扣款配置
     */
    @ConfElement(name = "tenant_deduct_config")
    public TenantDeductConfig tenantDeductConfig = TenantDeductConfig.defaultConfig();

    /**
     * 委外催记回传单次操作数据量
     */
    @ConfElement(name = "ares_job_batch_max_count")
    public int batchMaxCount = 500;

    /**
     * 委外催记回传总结码
     */
    @ConfElement(name = "ares_job_out_followup_record_summary_code")
    public List<String>  outFollowupRecordSummaryCode = Lists.newArrayList();

    /**
     * 委外催记回传文件路径
     */
    @ConfElement(name = "ares_job_out_followup_file_path")
    public String  outFollowupFilePath = "/limited_time_data_delivery/collection_records/";

    /**
     * 委外催记回传最大条数
     */
    @ConfElement(name = "ares_job_out_followup_count")
    public Integer  outFollowupCount = 10000;

    /**
     * 富强公证过期Limit
     */
    @ConfElement(name = "aresjob_notary_expired_limit")
    public Integer aresNotaryLimit = 500;


    /**
     * The Day clear batch max count.
     */
    @ConfElement(name = "ares_job_day_clear_batch_max_count")
    public int dayClearBatchMaxCount = 500;

    /**
     * The Case decision deal rule code change split quantity.
     */
    @ConfElement(name = "ares_job_deal_rule_code_change_split_quantity")
    public int caseDecisionDealRuleCodeChangeSplitQuantity = 300;

    /**
     * AI转人工算法配置
     */
    @ConfElement(name = "ai_to_manual_distribute")
    public AiToManualDistributeDTO aiToManualDistributeDTO = new AiToManualDistributeDTO();


    /**
     * AI转人工未配置规则码上限时默认上限
     */
    @ConfElement(name = "ai_transfer_manual_limit_default_value")
    public Integer aiTransferManualLimitDefaultValue = 100000;
    /**
     * RedisPipelinedSize
     */
    @ConfElement(name = "aresjob_redis_pipelined_size")
    private Integer aresJobRedisPipelinedSize = 1000;
    /**
     * 批量提交SQL条数
     */
    @ConfElement(name = "aresjob_sql_batch_size")
    private Integer aresJobSqlBatchSize = 500;
    /**
     * 北森员工信息同步配置
     */
    @ConfElement(name = "aresJob_innersso_config")
    private List<InnerssoConfigDTO> innerssoConfigDTOList;
    /**
     * 天津滨海短信文件生成配置
     */
    @ConfElement(name = "aresjob_tianjinbinhai_config")
    private TianJinBinHaiConfig tianJinBinHaiConfig;

    /**
     * 云短信会话归并相关配置
     */
    @ConfElement(name = "cloudWorkPhongMsgMergeSessionLoadNum")
    private CloudWorkPhoneSmsMergeSessionConfig mergeSessionConfig;

    /**
     * DP配置
     */
    @ConfElement(name = "aresjob_dp_config")
    private final DpOssConfig dpOssConfig = DpOssConfig.defaultConfig();
    /**
         * Job配置
     */
    @ConfElement(name = "aresjob_job_config")
    private final JobConfig jobConfig = JobConfig.defaultConfig();


    /**
     * 默认微信账户
     */
    @ConfElement(name = "aresjob_default_wechat_username")
    private String defaultWechatName = "111";

    @ConfElement(name = "ares_job_batch_count")
    private Integer aresJobBatchCount = 1000;

    /**
     * 批量提交SQL条数
     */
    @ConfElement(name = "ares_sql_batch_size")
    private Integer aresSqlBatchSize = 500;
    /**
     * 租户协催分案配置
     */
    @ConfElement(name = "aresjob_tenant_case_assist_distribute")
    private Map<String, TenantCaseAssistDistributeConfigs> tenantCaseAssistDistributeConfigs = new HashMap<>();
    /**
     * 人脸识别配置
     */
    @ConfElement(name = "aresplus_face_recognize_config")
    private FaceRecognizeConfig faceRecognizeConfig = FaceRecognizeConfig.defaultConfig();

    /**
     * AI自动摘要批量处理的条数
     */
    @ConfElement(name = "ai_auto_summary_batch_size")
    private Integer aiAutoSummaryBatchSize = 10;

    /**
     * AI自动摘要一次job处理的最大条数
     */
    @ConfElement(name = "ares_job_ai_auto_call_record_limit")
    private Integer aresJobAiAutoCallRecordLimit = 2500;

    /**
     * 案件分配配置
     */
    @ConfElement(name = "ares_job_case_allot_config")
    private CaseAllotConfig aresJobCaseAllotConfig = new CaseAllotConfig();


    /**
     * ai小结job队列限制
     */
    @ConfElement(name = "aresjob_ai_summary_job_queue_limit")
    public Integer aiSummaryJobQueueLimit = 1000;
    /**
     * ai小结mq队列限制
     */
    @ConfElement(name = "aresjob_ai_summary_mq_queue_limit")
    public Integer aiSummaryMqQueueLimit = 400;


    /**
     * ai剧本redis时间
     */
    @ConfElement(name = "aresjob_ai_script_redis_time")
    public Integer aiScriptRedisTime = 1;

    /**
     * ai剧本消费时间
     */
    @ConfElement(name = "aresjob_ai_script_consumer_time")
    public String aiScriptConsumerTime = "8-23";

    /**
     * The Ai script feature keys.
     */
    @ConfElement(name = "aresjob_ai_script_feature_keys")
    public List<FeatureComputeRequest.FeatureConfig> aiScriptFeatureKeys = Lists.newArrayList();
}
