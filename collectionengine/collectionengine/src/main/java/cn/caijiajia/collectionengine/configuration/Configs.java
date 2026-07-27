package cn.caijiajia.collectionengine.configuration;

import cn.caijiajia.collectionengine.bo.*;
import cn.caijiajia.collectionengine.enums.CommonState;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class Configs {


    /**
     * 分案并发处理线程数、批量案件数配置
     */
    @ConfElement(name = "collection_case_decision_config")
    private CaseDecisionConfigBo caseDecisionConfigBo = new CaseDecisionConfigBo();
    /**
     * 数禾入催策略分案依赖的离线特证
     */
    @ConfElement(name = "collection_offline_feature_tag_config")
    private List<CaseDecisionOfflineTagConfigBo> caseDecisionOfflineTagConfigBoList;

    /**
     * runbizflow 配置信息
     */
    @ConfElement(name = "runbizflow_config")
    private RunBizFlowConfigBo runBizFlowConfigBo = new RunBizFlowConfigBo();

    /**
     * 中间表同步参数配置
     */
    @ConfElement(name = "collection_case_migrate_config")
    private CaseMigrateConfigBo caseMigrateConfigBo = new CaseMigrateConfigBo();

    /**
     * 日志打印开关
     */
    @ConfElement(name = "collection_log_switch")
    private Integer logSwitch=0;

    @ConfElement(name = "collectionengine_predictCall_threadNum")
    private Integer predictCallThreadNum = 20;

    /**
     * 分案提供的配置流程
     */
    @ConfElement(name = "collection_case_decision_html_config")
    private Map<String,String> bizHtmlConfig;

    /**
     * 页面分案空跑分片数
     */
    @ConfElement(name = "collection_case_decision_html_shardingTotals")
    private Integer shardingTotals = 16;

    @ConfElement(name = "collectionengine_overdue_user_msg_compute_config")
    private Map<String,String> overdueUserLoginMsgComputeConfig= Maps.newHashMap();

    /**
     * 预测外呼案件并发处理线程数、批量案件数配置
     */
    @ConfElement(name = "collectionengine_predict_call_strategy_config")
    private PredictCallStrategyExecuteConfigBo predictCallStrategyExecuteConfigBo = new PredictCallStrategyExecuteConfigBo();

    /**
     * 排班连续工作天数限制
     */
    @ConfElement(name = "collectionengine_schedule_work_days_limit")
    private Integer scheduleWorkDaysLimit = 6;

    /**
     * 排班连续休息天数限制
     */
    @ConfElement(name = "collectionengine_schedule_rest_days_limit")
    private Integer scheduleRestDaysLimit = 1;
    /**
     * 案件实时推荐-调度规则开关(DISABLED/ENABLED)
     */
    @ConfElement(name = "collectionengine_case_recommend_rule_flag")
    private String caseRecommendRuleFlag = CommonState.DISABLED.name();
    /**
     * 案件实时推荐-近期：分钟
     */
    @ConfElement(name = "collectionengine_case_recommend_history_time_limit")
    private Integer caseRecommendHistoryTimeLimit = 10;
    /**
     * 案件实时推荐-取案件PageSize限制
     */
    @ConfElement(name = "collectionengine_case_recommend_page_size_limit")
    private Integer caseRecommendPageSizeLimit = 1000;
    /**
     * 案件实时推荐-取案件MaxSize限制
     */
    @ConfElement(name = "collectionengine_case_recommend_max_size_limit")
    private Integer caseRecommendMaxSizeLimit = 10000;

    /**
     * 案件实时推荐job配置
     */
    @ConfElement(name = "collectionengine_recommend_job_config")
    private RecommendJobConfigBo recommendJobConfigBo = new RecommendJobConfigBo();

    /**
     * 数据库批量保存每次最大数量
     */
    @ConfElement(name = "collectionengine_sql_batch_save_max_size")
    private Integer sqlBatchSaveMaxSize = 500;


    /**
     * 发短信bizKey
     */
    @ConfElement(name = "collectionengine_send_sms_biz_key")
    private String sendSmsBizKey="PF-collectionSys-2024-07-021719888213311";

    /**
     * 话务记录保存时间
     */
    @ConfElement(name = "collectionengine_call_record_exist_date")
    private Integer callRecordExistDate = 90;

    /**
     * 话务结果code表
     */
    @ConfElement(name = "collectionengine_call_result_code_table")
    private List<Integer> callResultCodeTable = Lists.newArrayList(-3,0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27);

    /**
     * 微信bizKey
     */
    @ConfElement(name = "collectionengine_wechat_biz_key")
    private String wechatBizKey="PF-collectionSys-2025-01-151736922414927";

    @ConfElement(name = "collectionengine_tel_service_call_uuid")
    private Map<String,List<String>> telServiceCallUuid = new HashMap<>();

    /**
     * ai动作事件key
     */
    @ConfElement(name = "collectionengine_ai_strategy_key")
    private String aiStrategyKey = "PF-collectionSys-2024-07-021719888213311";

    /**
     * auto_scheduling
     */
    @ConfElement(name = "auto_scheduling")
    private Map<String, Integer> autoScheduling = new HashMap();
}
