
package cn.caijiajia.collection.configuration;

import cn.caijiajia.collection.bo.*;
import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.collectionengine.ReductionConf;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.resp.DictEntryResp;
import cn.caijiajia.collection.dto.OutSupplierRouteDto;
import cn.caijiajia.collection.dto.ReductionStrategyDTO;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.operationcommon.data.sync.config.DataSyncConfig;
import cn.caijiajia.operationcommon.data.sync.config.EsIndexConfig;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import org.apache.commons.collections.map.HashedMap;

import java.util.*;


/**
 * 配置
 */
@AppConf
@Getter
public class Configs {

    @ConfElement(name = "collection_avaya_csv_parse_config")
    private Map<String, Map<String, String>> avayaCsvParseConfig;
    @ConfElement(name = "collection_kunli_csv_parse_config")
    private Map<String, Map<String, String>> kunLiCsvParseConfig; // 鲲鲤催记数据和催收表字段映射
    @ConfElement(name = "collection_mock_amque_controller")
    private Integer mockAmqueController;
    @ConfElement(name = "collection_run_max_minutes")
    private Integer batchRunningMaxMinutes;
    @ConfElement(name = "collection_job_batch_num")
    private Integer jobBatchNum;
    @ConfElement(name = "collection_select_limit")
    private Integer batchSelectLimit;
    @ConfElement(name = "collection_await_time_out")
    private Long awaitTimeOut;
    @ConfElement(name = "collection_label_config")
    private Map<String, String> labelConfig;
    @ConfElement(name = "collection_voice_rec_nums")
    private String collectionVoiceRecNums;
    @ConfElement(name = "collection_voice_template_id")
    private String collectionTemplateId;
    @ConfElement(name = "collection_dialer_result_switch")
    private Integer dialerResultSwitch;

    @ConfElement(name = "collection_page_size")
    private Integer pageSize = 5000;

    @ConfElement(name = "collection_pre_loan_label_flag")
    private Integer preLoanLabelFlag = 0;

    @ConfElement(name = "collection_out_source_job")
    private OutSourceJobConf outSourceJobConf = new OutSourceJobConf();

    @ConfElement(name = "collection_data_store_config")
    private List<String> dataStoreConfig = Lists.newArrayList();

    @ConfElement(name = "collection_snapshot_thread_num")
    private Integer snapshotThreadNum = 5;

    @ConfElement(name = "collection_datahub_daily")
    private CollectionDailyBO collectionDailyBO = new CollectionDailyBO();

    @ConfElement(name = "province_code")
    private JSONObject provinceCode;

    @ConfElement(name = "city_code")
    private JSONObject cityCode;

    @ConfElement(name = "fotic_upload_data_config")
    private JSONObject foticUploadConfig;
    @ConfElement(name = "collection_bscore_query_type")
    private String bscoreQueryType = "1";

    //云电猫配置 start
    // 逾期用户推送配置
    @ConfElement(name = "ydm_param")
    private YdmParamConf ydmParam = new YdmParamConf();

    // M0用户还款提醒推送配置
    @ConfElement(name = "reminder_task_conf")
    private ReminderTaskConf reminderTaskConf = new ReminderTaskConf();
    //云电猫配置 stop

    @ConfElement(name = "collection_replace_str_regs")
    private List<String> replaceStrRegs = Lists.newArrayList();

    //资易通贷后邦配置 start
    @ConfElement(name = "collection_weiwei_param")
    private WeiweiParamBo weiweiParam = new WeiweiParamBo();
    //资易通贷后邦 stop

    // 统一存放对接的外包商接口配置 start
    @ConfElement(name = "collection_out_source_param_conf")
    private Map<String, OutSourceParamConf> outSourceParamConfMap = Maps.newHashMap();


    @ConfElement(name = "out_supplier_route_conf")
    private Map<Long, OutSupplierRouteDto> outSupplierRouteDtoMap = Maps.newHashMap();

    // end
    // 统一存放对接的队列配置 start
    @ConfElement(name = "collection_out_flow_param_conf")
    private Map<String, OutFlowConfParamConf> outFlowConfParamConfHashMap = Maps.newHashMap();
    // end

    //用户是否需用从realrisk查询behaviorScoreInfo配置,1是开
    @ConfElement(name = "user_behavior_score_info")
    private Integer userBehaviorScoreInfo = 1;

    // sftp 服务器配置
    @ConfElement(name = "collection_sftp_server")
    private SftpServer sftpServer;

    // 兴业电话录影文件打包配置
    @ConfElement(name = "collection_xing_ye_pack_conf")
    private XingYePackConf xingYePackConf;

    // avaya音频文件下载配置
    @ConfElement(name = "collection_avaya_down_conf")
    private AvayaDownConf avayaDownConf = new AvayaDownConf();

    // avaya音频文件下载配置
    @ConfElement(name = "collection_record_info_sync_conf")
    private RecordInfoSyncConf recordInfoSyncConf = new RecordInfoSyncConf();

    // 页面分页等配置
    @ConfElement(name = "collection_page_conf")
    private PageConf pageConf = new PageConf();

    // 获取资信信息
    @ConfElement(name = "collection_credit_creditcore_token")
    private Map<String, Map<String, String>> creditCreditCoreToekn = Maps.newHashMap();

    // 催记解析配追
    @ConfElement(name = "collection_outsourcing_record_conf")
    public OutsourcingRecordConf outsourcingRecordConf = new OutsourcingRecordConf();

    // avaya音频文件清理配置
    @ConfElement(name = "collection_avaya_del_conf")
    private AvayaDelConf avayaDelConf = new AvayaDelConf();

    // 迁移sftp上avaya文件配置
    @ConfElement(name = "collection_avaya_sftp_2_s3_conf")
    private List<AvayaSftp2S3Conf> avayaSftp2S3ConfList = Lists.newArrayList();

    // 催记 sftp 服务器配置
    @ConfElement(name = "collection_cuiji_sftp_server")
    private CuijiSftpServer cuijiSftpServer = new CuijiSftpServer();

    //推送案件到外包服务器配置 start
    @ConfElement(name = "collection_c2o_param_conf")
    private C2OParamConf c2OParamConf = new C2OParamConf();
    //推送案件到外包服务器配置 stop

    // 休眠时间 start
    @ConfElement(name = "collection_sleep_time_conf")
    private SleepTime sleepTime = new SleepTime();
    // 休眠时间 end

    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartner;

    // 数据库访问步长（导出电销通话录音文件的s3地址场景引入）
    @ConfElement(name = "collection_quality_inspection_database_step_length")
    private Integer databaseStepLength = 1000;

    @ConfElement(name = "collection_quality_inspection_folder_name")
    private String qualityInspectionFolderName = "dianxiao_domain";

    @ConfElement(name = "collection_quality_amque_phone_type")
    private String qualityAmquePhoneType;

    @ConfElement(name = "collection_quality_ares_phone_type")
    private String qualityAresPhoneType;

    @ConfElement(name = "riskoperation_field_filter_v2")
    private Map<String, List<String>> fieldConfigs = Maps.newHashMap();

    @ConfElement(name = "riskoperation_desensitized_path")
    private Map<String, List<String>> desensitizedConf = Maps.newHashMap();

    @ConfElement(name = "kl_collection_status_config")
    private Map<String, String> klCollectionStatusConfig = Maps.newHashMap();

    @ConfElement(name = "kunli_collection_record_status_configs")
    private Map<String, Map<String, String>> klColStatusEnumConfig = Maps.newHashMap();

    @ConfElement(name = "collection_toggle_mapping")
    private Map<String, Integer> toggleMapping; // 系统功能开关控制集；注：后续所有开关都可在此增加

    // http请求超时阈值设置
    @ConfElement(name = "collection_http_time_out_threshold")
    private Map<String, Integer> httpTimeOutThreshold;

    @ConfElement(name = "collection_max_out_source_batch_id")
    private Long maxOutsourceBatchId = 600L;

    // 存放手别对应的取值字段
    @ConfElement(name = "collection_out_source_hand_conf")
    private OutSourceHandConf outSourceHandConf = new OutSourceHandConf();

    @ConfElement(name = "collection_out_source_hand_count_field") // 手别管理字段
    private LinkedHashMap<String, String> outsourceHandCountField;

    @ConfElement(name = "collection_out_source_admin_email_list") // 委外管理员邮箱列表
    private List<String> outsourceAdminEmailList = Lists.newArrayList();

    @ConfElement(name = "collection_out_source_folderName") // 委外文件s3/oss上传目录
    private String outsourceFolderName = "outsource";

    // 发送邮件报告配置
    @ConfElement(name = "collection_alert_push_email_conf")
    private AlertPushEmailConf alertPushEmail = new AlertPushEmailConf();

    @ConfElement(name = "collection_record_mobile_prefix")
    private String mobilePrefix = "87";

    @ConfElement(name = "collection_sftp_clean_conf")
    private List<SftpCleanParamConf> sftpCleanParamConfList;

    @ConfElement(name = "collection_out_source_unit_conf")  // 外包后手段公司配置
    private Map<String, String> outSourceUnits;

    // 数据清理相关
    @ConfElement(name = "echo_table_clean_param_conf")
    private Map<String, TableCleanParamBo> tableCleanParamMap = Maps.newHashMap();

    @ConfElement(name = "echo_data_migration_execute_count")
    private Integer dataMigrationExcCount = 6000;  // 每次迁移任务最多执行循环次数

    @ConfElement(name = "collection_api_log_conf")
    private ApiLogConf apiLogConf = new ApiLogConf();

    // 开关状态标志
    @ConfElement(name = "collection_flag_conf")
    private FlagConf flagConf = new FlagConf();





    @ConfElement(name = "effective_contact")
    private String effectiveContactStr = "PTP,HPTP,拒绝还款(RTP),CDLT,LMS,OPTP,发起扣款(CIF),争议(DISP),管制(CLR),不配合转告," +
            "否认认识,YJJD(接通后无对话),日后勿扰,HOLD,转组长处理(TRAIN),投诉处理,异常挂断YCGD,Callback(预测),OUGT(预测),转伪冒处理(FRAU),";

    @ConfElement(name = "invalid_contact")
    private String invalidContactStr = "BUSY,NOAS,再打一次(REC),OUGT,非本人号码(Wrong#),空坏号(Bad#),NOEX,OFF,YJJD,TNIS," +
            "客户不存在(NOCH),客户离职(CHQJ),无法接通(WFJT),疑似屏蔽,拒接,MST,";

    @ConfElement(name = "tencent_push_size")
    private Integer tencentPushSize = 1000;

    @ConfElement(name = "woyang_push_size")
    private Integer woyangPushSize = 1000;

    @ConfElement(name = "save_req_flag")
    private Integer saveReqFlag = 1;

    @ConfElement(name = "tencent_mock")
    private Integer tencentMock = 1;

    @ConfElement(name = "woyang_mock")
    private Integer woyangMock = 1;

    @ConfElement(name = "old_supplier_mock")
    private Integer oldSupplierMock = 1;

    @ConfElement(name = "collection_batch_map")
    private Map<String, BatchDataConfContext> batchDataConfMap = Maps.newHashMap();

    @ConfElement(name = "collection_repair_batch_conf")
    private RepairBatchConf repairBatchConf=new RepairBatchConf();
    //催记回调校验白名单
    @ConfElement(name = "collection_record_callback_check_white_list")
    private Map<String, List<String>> recordCalbackWhiteListConf = Maps.newHashMap();

    @ConfElement(name = "collection_record_callback_count")
    private Integer callBackCount = 1000;

    @ConfElement(name = "collection_record_downLoad_fix_switch")
    private Integer recordDownLoadFixSwitch = 1;

    @ConfElement(name = "collection_eLawyer_letter_short_url_recycle_time")
    private Integer shortUrlRecycleTime = 0;

    /**
     * 委外推送订单过滤开关，1是开，0是关
     */
    @ConfElement(name = "collection_order_filter_status_switch")
    private String orderFilterStatusSwitch = "0";

    /**
     * 名单平台法诉configCode
     */
    @ConfElement(name = "list_hub_law_order_config_code")
    private String listLawConfigCode = "G202009141";

    /**
     * 名单平台待出让configCode
     */
    @ConfElement(name = "list_hub_sold_order_config_code")
    private String listSoldConfigCode = "G202009142";

    /**
     * 订单字段
     */
    @ConfElement(name = "out_source_order_field")
    private LinkedHashMap<String, String> outsourceOrderField ;

    /**
     * 腾讯云和马上调用外部接口日志打印开关
     */
    @ConfElement(name = "out_source_log_switch")
    private String outsourceLogSwitch ;

    @ConfElement(name = "collection_out_source_id_mapping")  // 外包队列id映射
    private Map<String, String> outSourceIdMapping;

    @ConfElement(name = "collection_out_source_manual_queue")  // 手动队列id检查
    private Map<String, String> outSourceManualQueueMap = Maps.newHashMap();


    @ConfElement(name = "collection_out_source_jiusiai_queue")  // 94AI催收配置
    private Map<String, Map<String,String>> outSourceJiuSiaiQueueMap = Maps.newHashMap();;

    @ConfElement(name = "collection_mashang_black_list")
    private List<String> maShangBlackList=Lists.newArrayList();

    /**
     * 供应商sftp服务配置
     */
    @ConfElement(name="collection_supplier_sftp_server")
    private Map<String,SftpServer> supplierSftpServer;

    /**
     * 用户扩展信息key,标签和魔方key
     */
    @ConfElement(name="collection_user_extend_info_keys")
    private Map<String,String> userExtendInfoKeys;
    /**
     * 排休队列
     */
    @ConfElement(name="collection_manual_queue")
    private Map<String,String> manualQueue= Maps.newHashMap();

    /**
     * 百融outsource_id
     */
    @ConfElement(name = "bai_rong_outsource_id")
    private String baiRongOutsourceId ;

    /**
     * 百融bucket_name
     */
    @ConfElement(name = "bai_rong_bucket_name")
    private String baiRongBucketName ;

    /**
     *
     */
    @ConfElement(name = "collection_ares_call_reacods_2_woyang_qa_pageSize")
    private Integer aresCallRecordsPageSize=500;


    /**
     * ares录音文件在oss的目录
     */
    @ConfElement(name = "collection_ares_voice_oss_dir")
    private String aresVoiceOssDir;


    @ConfElement(name="kunli_cuiji_fix_data_config")
    private Map<String,Integer> kunliFixDataMap;

    @ConfElement(name = "collection_aochuang_config")
    private Map<String, String> aochuangConfigMap = Maps.newHashMap();

    /**
     *队列和规则码映射
     */
    @ConfElement(name = "rule_code_queue_mapping")
    private Map<String, String> ruleCodeQueueMap = Maps.newHashMap();

    @ConfElement(name = "amque_person_contact_special_symbols")
    public List<String> amquePersonContactSpecialSymbols = new ArrayList<>();

    @ConfElement(name = "ares_municipality")
    public List<String> aresMunicipality= new ArrayList<>();

    @ConfElement(name = "collection_kunli_import")
    public int collectionKunLiImport = 1;
    /**
     * 扩展字段用户登录时间key
     */
    @ConfElement(name = "extend_data_login_time_key")
    private String extendDataLoginTimeKey;

    /**
     * 扩展字段用推荐拨打评分Key1
     */
    @ConfElement(name = "extend_data_recommend_score_key1")
    private String extendDataRecommendScoreKey1;

    /**
     * 扩展字段用推荐拨打评分Key2
     */
    @ConfElement(name = "extend_data_recommend_score_key2")
    private String extendDataRecommendScoreKey2;

    // 扩展字段推送key时间配置
    @ConfElement(name = "extend_data_time_config_by_key")
    private Map<String, Map<String, String>> extendDataTimeConfigByKey;


    @ConfElement(name = "LAWSUIT_FILE_DAY")
    public String lawsuitFileDay = "01";

    @ConfElement(name = "LAWSUIT_FILE_PATH")
    public String lawsuitFilePath = "dp_ads_app_collect_sit.db";

    @ConfElement(name = "LAWSUIT_OSS_DAY")
    public String lawsuitOssDay = "01";

    /**
     *贷后催收特殊资方订单过滤配置
     */
    @ConfElement(name = "collection_special_fund_order_filter")
    private Map<String, String> collectionSpecialFundOrderFilter = Maps.newHashMap();
    /**
     * 减免策略默认数据
     */
    @ConfElement(name = "collection_reduction_strategy_default")
    public ReductionStrategyDTO reductionStrategyDTO = ReductionStrategyDTO.builder()
            .customerLevel(CollectionConstants.DEFAULT_ERROR)
            .canCurrentPlanAdjust(false)
            .canAllPlanAdjust(false)
            .lastSixInterestChargesAmount(0)
            .build();

    //Ai录音同步录音库配置
    @ConfElement(name = "realtime_ai_records_min_max_id")
    private Map<String, Long> realtimeAiRecordsMinMaxId = new HashedMap();

    // AI录音同步录音库回调接口url
    @ConfElement(name = "realtime_ai_records_call_back_url")
    private String realtimeAiRecordsCallBackUrl = "";

    //AI催记实时回调发送消息同步录音开关
    @ConfElement(name = "realtime_ai_records_send_msg_config")
    private Integer realtimeAiRecordsSendMsgConfig = 1;
    /**
     * 减免支持的租户Code
     */
    @ConfElement(name = "reduction_support_tenant_code")
    private List<String> reductionSupportTenantCodes = Collections.singletonList("shuhe");

    //输入项缓存配置
    @ConfElement(name = "feature_key_conf")
    private FeatureKeyConf featureKeyConf = new FeatureKeyConf();



    @ConfElement(name = "collection_kuli_aes_key")
    private String kuliAesKey = "9ed323476339ec9d";


    @ConfElement(name = "send_phonecode_msg_config")
    private String sendPhoneCodeMsgConfig = "open";


    @ConfElement(name = "collection_aif_data_file_path")
    public String aifDataFilePath = "dp_ads_app_collect_sit.db";

    @ConfElement(name = "ares_person_contact_special_symbols")
    public List<String> aresPersonContactSpecialSymbols = new ArrayList<>();


    /**
     * 生成协议重试次数
     */
    @ConfElement(name = "collection_create_lawyer_letter_retry_num")
    private Integer createLawyerLetterRetryNum = 5;
    /**
     * 电子律师函事件code
     */
    @ConfElement(name = "collection_lawyer_letter_event_code")
    private String lawyerLetterEventCode = "usr_cuishou_dzlsh_suc";

    @ConfElement(name = "supplier_connect_rate_job_sum_time")
    private Map<String, List<String>> supplierConnectRateJobSumTime = new HashMap<>();
    /**
     * 减免配置
     */
    @ConfElement(name = "collection_reduction_config")
    private ReductionConf reductionConf = ReductionConf.defaultConfig();

    /**
     * 过程标、处置标
     */
    @ConfElement(name = "aresplus_order_tag_type_filter")
    private OrderTagTypeFilterConfigBO tagTypeConfig = OrderTagTypeFilterConfigBO.defaultConfig();


    /**
     * callRecordUrlBucket
     */
    @ConfElement(name = "collection_call_record_url_bucket")
    private Map<String,String> callRecordUrlBucket = new HashMap<>();

    /**
     * callRecordUrlBucket
     */
    @ConfElement(name = "collection_asr_push_topic")
    private Map<String,String> asrPushTopic = new HashMap<>();

    /**
     * bpmUid
     */
    @ConfElement(name = "collection_bpm_uid")
    private String bpmUid = "7bb818e8-7914-4862-b45e-bc7546681111";


    /**
     * ares_host
     */
    @ConfElement(name = "collection_ares_host")
    private String aresHost = "http://moka.dmz.sit.caijj.net/aresui/ares/fetchCollectionInfo/download?token=";

    /**
     * 借款交易tab页businessType列表
     */
    @ConfElement(name = "customersystem_trade_business_types_filter")
    private List<String> businessTypesFilter;
    /**
     * 资方映射
     */
    @ConfElement(name = "customersystem_trade_asset_bank_mapping")
    private Map<String, String> assetBankMapping;
    /**
     * 资产类型列表
     */
    @ConfElement(name = "riskoperation_asset_type_list")
    private List<DictEntryResp> assetTypeList = new ArrayList<>();
    /**
     * 订单欠款状态
     */
    @ConfElement(name = "customersystem_status_stage_order_arrears")
    private List<String> orderArrearsStatus;
    /**
     * 账户类型映射
     */
    @ConfElement(name = "customersystem_account_type_mapping")
    private Map<String, String> accountTypeMapping;
    /**
     * 协议支付assetBank相关配置
     */
    @ConfElement(name = "cardengine_sign_card_asset_bank")
    private Map<String, Map<String, Map<String, Boolean>>> assetBankConfig;
    /**
     * 数据同步配置
     */
    @ConfElement(name = "collection_data_sync_config")
    private DataSyncConfig dataSyncConfig;
    /**
     * Es索引配置
     */
    @ConfElement(name = "collection_es_index_config")
    private Map<String, EsIndexConfig> esIndexConfigMap;
}
